const StoreApp = {
  user: null,
  cartCount: 0,

  async boot(active) {
    this.renderShell(active);
    try { this.user = await Qinghe.get("/api/auth/me"); } catch (e) { this.user = null; }
    if (this.user) {
      try {
        const cart = await Qinghe.get("/api/cart");
        this.cartCount = cart.reduce((sum, line) => sum + line.quantity, 0);
      } catch (e) { this.cartCount = 0; }
    }
    this.renderUser();
  },

  renderShell(active) {
    const header = document.getElementById("site-header");
    if (!header) return;
    header.innerHTML = `
      <div class="topbar"><div class="wrap topbar-inner">
        <a class="brand" href="/index.html">
          <div class="brand-mark">
            <svg width="22" height="22" viewBox="0 0 22 22" fill="none"><path d="M4 15c5-.6 8.5-4.6 9.4-10.4C18 7.4 20 12 18.8 16.4 14.4 17.6 8.8 17 4 15z" fill="#f6f1e8"/></svg>
          </div>
          <div><strong>青禾优选</strong><span>田间到餐桌的日常好物</span></div>
        </a>
        <nav class="nav">
          <a href="/index.html" class="${active === "home" ? "active" : ""}">首页</a>
          <a href="/index.html#goods" class="${active === "goods" ? "active" : ""}">全部商品</a>
          <a href="/cart.html" class="${active === "cart" ? "active" : ""} cart-link">购物车<span class="badge" id="cart-badge" hidden>0</span></a>
          <a href="/orders.html" class="${active === "orders" ? "active" : ""}">我的订单</a>
        </nav>
        <form class="search" id="search-form">
          <input id="search-input" placeholder="搜索商品" />
          <button type="submit">搜索</button>
        </form>
        <div class="userbox" id="userbox"></div>
      </div></div>`;
    const footer = document.getElementById("site-footer");
    if (footer) {
      footer.innerHTML = `<div class="wrap footer">青禾优选 · 社区生鲜与日用零售 · 满 99 元包邮，未满收取运费 8 元<br>客服时间 9:00-21:00 · 本站为演示商城，支付为模拟流程</div>`;
    }
    const form = document.getElementById("search-form");
    if (form) {
      form.addEventListener("submit", (e) => {
        e.preventDefault();
        const q = document.getElementById("search-input").value.trim();
        location.href = "/index.html?keyword=" + encodeURIComponent(q) + "#goods";
      });
    }
  },

  renderUser() {
    const box = document.getElementById("userbox");
    const badge = document.getElementById("cart-badge");
    if (badge) {
      badge.hidden = this.cartCount <= 0;
      badge.textContent = this.cartCount;
    }
    if (!box) return;
    if (!this.user) {
      box.innerHTML = `<a class="ghost" href="/login.html">登录</a><a class="btn" href="/register.html">注册</a>`;
      return;
    }
    box.innerHTML = `<span>${this.user.nickname}</span><button class="ghost" id="logout-btn">退出</button>`;
    document.getElementById("logout-btn").onclick = async () => {
      await Qinghe.post("/api/auth/logout");
      location.href = "/index.html";
    };
  },

  requireLogin() {
    if (!this.user) {
      location.href = "/login.html?next=" + encodeURIComponent(location.pathname + location.search);
      return false;
    }
    return true;
  }
};
