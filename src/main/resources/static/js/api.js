const Qinghe = {
  async request(url, options = {}) {
    const opts = {
      credentials: "include",
      headers: { "Content-Type": "application/json", ...(options.headers || {}) },
      ...options
    };
    const res = await fetch(url, opts);
    const text = await res.text();
    let data = null;
    try { data = text ? JSON.parse(text) : null; } catch (e) { data = { message: text }; }
    if (!res.ok) {
      const err = new Error((data && data.message) || "请求失败，请稍后重试");
      err.status = res.status;
      throw err;
    }
    return data;
  },
  get(url) { return this.request(url); },
  post(url, body) { return this.request(url, { method: "POST", body: JSON.stringify(body || {}) }); },
  put(url, body) { return this.request(url, { method: "PUT", body: JSON.stringify(body || {}) }); },
  del(url) { return this.request(url, { method: "DELETE" }); },
  money(value) {
    const num = Number(value || 0);
    return "¥" + num.toFixed(2);
  },
  toast(message) {
    let el = document.querySelector(".toast");
    if (!el) {
      el = document.createElement("div");
      el.className = "toast";
      document.body.appendChild(el);
    }
    el.textContent = message;
    el.classList.add("show");
    clearTimeout(this._toastTimer);
    this._toastTimer = setTimeout(() => el.classList.remove("show"), 2200);
  },
  qs(name) {
    return new URLSearchParams(location.search).get(name);
  },
  escape(value) {
    return String(value ?? "").replace(/[&<>"']/g, (ch) => ({
      "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    }[ch]));
  },
  productImages: {
    "云南高原蓝莓": "/img/products/blueberry.jpg",
    "烟台红富士苹果": "/img/products/apple.jpg",
    "赣南脐橙礼盒": "/img/products/orange.jpg",
    "海南金钻凤梨": "/img/products/pineapple.jpg",
    "五常稻花香大米": "/img/products/rice.jpg",
    "青禾石磨小麦粉": "/img/products/flour.jpg",
    "东北黑木耳": "/img/products/wood-ear.jpg",
    "明前龙井": "/img/products/longjing.jpg",
    "桂花乌龙茶包": "/img/products/oolong.jpg",
    "红枣桂圆枸杞茶": "/img/products/jujube-tea.jpg",
    "竹纤维毛巾三件套": "/img/products/towels.jpg",
    "香樟木衣架": "/img/products/hangers.jpg",
    "手撕牛肉干": "/img/products/beef-jerky.jpg",
    "每日坚果混合装": "/img/products/nuts.jpg",
    "海苔脆片原味": "/img/products/seaweed.jpg",
    "山茶花氨基酸洗发露": "/img/products/shampoo.jpg",
    "青禾草本牙膏": "/img/products/toothpaste.jpg",
    "无香洗衣液": "/img/products/detergent.jpg"
  },
  imageOf(product) {
    const name = (product && (product.name || product.productName)) || "";
    return this.productImages[name] || "";
  },
  cover(product, large) {
    const name = (product && (product.name || product.productName)) || "";
    const src = this.imageOf(product);
    const cls = large ? "cover" : "mini-cover";
    if (src) {
      return `<div class="${cls}"><img src="${src}" alt="${this.escape(name)}"></div>`;
    }
    return `<div class="${cls} placeholder"><span>暂无图片</span></div>`;
  }
};
