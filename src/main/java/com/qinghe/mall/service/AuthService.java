package com.qinghe.mall.service;

import com.qinghe.mall.domain.Role;
import com.qinghe.mall.domain.UserAccount;
import com.qinghe.mall.dto.Requests;
import com.qinghe.mall.dto.Views;
import com.qinghe.mall.repo.UserAccountRepository;
import com.qinghe.mall.support.BizException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final SecurityContextRepository securityContextRepository;

    public AuthService(UserAccountRepository users, PasswordEncoder passwordEncoder,
                       SecurityContextRepository securityContextRepository) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.securityContextRepository = securityContextRepository;
    }

    @Transactional
    public Views.UserView register(Requests.RegisterRequest request, HttpServletRequest httpRequest,
                                   HttpServletResponse httpResponse) {
        if (users.existsByAccount(request.phone())) {
            throw new BizException("该手机号已注册，请直接登录");
        }
        UserAccount user = new UserAccount();
        user.setAccount(request.phone());
        user.setPhone(request.phone());
        user.setNickname(request.nickname().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.CUSTOMER);
        user.setCreatedAt(LocalDateTime.now());
        users.save(user);
        establishSession(user, httpRequest, httpResponse);
        return Views.UserView.from(user);
    }

    public Views.UserView login(Requests.LoginRequest request, HttpServletRequest httpRequest,
                                HttpServletResponse httpResponse) {
        UserAccount user = users.findByAccount(request.account().trim())
                .orElseThrow(() -> new BizException(401, "账号或密码不正确"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BizException(401, "账号或密码不正确");
        }
        establishSession(user, httpRequest, httpResponse);
        return Views.UserView.from(user);
    }

    public Views.UserView currentUser() {
        return Views.UserView.from(requireUser());
    }

    public UserAccount requireUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new BizException(401, "请先登录");
        }
        return users.findByAccount(authentication.getName())
                .orElseThrow(() -> new BizException(401, "登录已失效，请重新登录"));
    }

    public UserAccount requireAdmin() {
        UserAccount user = requireUser();
        if (user.getRole() != Role.ADMIN) {
            throw new BizException(403, "没有权限访问该功能");
        }
        return user;
    }

    public void logout(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    private void establishSession(UserAccount account, HttpServletRequest request, HttpServletResponse response) {
        User principal = (User) User.withUsername(account.getAccount())
                .password(account.getPasswordHash())
                .roles(account.getRole().name())
                .build();
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }
}
