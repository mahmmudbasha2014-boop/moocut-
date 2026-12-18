"use strict";
const DB_KEY = "abobasha_db_v1";
const $ = id => document.getElementById(id);
const bridge = window.AndroidBridge || null;

/* كل المبالغ تخزن قروش (أعداد صحيحة). الكميات عشرية (كجم/لتر) لكن القطعة صحيحة فقط */
let db = load();
let cart = [];
let scanMode = null;
let scanner = null;
let editingId = null;
let restockId = null;
let cashMode = "in";
let sellingNow = false;

/* حفظ آمن: لو الكتابة فشلت (مساحة ممتلئة مثلا) نرجع للحالة السابقة */
function mutate(fn) {
  const snapshot = localStorage.getItem(DB_KEY);
  try {
    fn();
    save();
  } catch (e) {
    try { if (snapshot !== null) localStorage.setItem(DB_KEY, snapshot); } catch (e2) {}
    try { db = JSON.parse(snapshot || "{\"products\":[],\"moves\":[]}"); } catch (e3) { db = { products: [], moves: [], meta: {}, debts: [] }; }
    cart = [];
    renderAll();
    toast("تعذر الحفظ: مساحة التخزين ممتلئة");
    return false;
  }
  return true;
}

function load() {
  try {
    const d = JSON.parse(localStorage.getItem(DB_KEY));
    if (d && Array.isArray(d.products) && Array.isArray(d.moves)) { if (!d.meta) d.meta = {}; if (!Array.isArray(d.debts)) d.debts = []; return d; }
  } catch (e) {}
  return { products: [], moves: [], meta: {}, debts: [] };
}
function save() { localStorage.setItem(DB_KEY, JSON.stringify(db)); }
function uid() { return Date.now().toString(36) + Math.floor(Math.random() * 1e4).toString(36); }

/* توحيد الإدخال الرقمي: الأرقام العربية المشرقية والمغربية، والفاصلة العشرية العربية "٫"،
   وفاصلة الآلاف "٬". بدونها تُرفض الكميات وتُبتر الكسور على لوحات المفاتيح العربية */
function normDigits(str) {
  return String(str)
    .replace(/[٠-٩]/g, d => "٠١٢٣٤٥٦٧٨٩".indexOf(d))
    .replace(/[۰-۹]/g, d => "۰۱۲۳۴۵۶۷۸۹".indexOf(d))
    .replace(/٫/g, ".")
    .replace(/٬/g, "");
}
function parseMoney(str) {
  const v = parseFloat(normDigits(str));
  if (isNaN(v)) return null;
  return Math.round(v * 100);
}
function fmt(p) {
  const v = Math.round(p) / 100;
  return (Math.abs(v % 1) < 0.005 ? v.toFixed(0) : v.toFixed(2));
}
function parseQty(str, unit) {
  const v = parseFloat(normDigits(str));
  if (isNaN(v) || v <= 0) return null;
  return unit === "piece" ? Math.round(v) : Math.round(v * 1000) / 1000;
}
function qtyFmt(q) {
  const v = Math.round(q * 1000) / 1000;
  return (v % 1 === 0 ? v.toFixed(0) : String(v));
}
function unitName(u) { return u === "kg" ? "كجم" : u === "l" ? "لتر" : "قطعة"; }
function todayStart() { const d = new Date(); d.setHours(0, 0, 0, 0); return d.getTime(); }
function timeStr(ts) { const d = new Date(ts); return d.getHours().toString().padStart(2,"0") + ":" + d.getMinutes().toString().padStart(2,"0"); }
function dateStr(ts) { const d = new Date(); const t = new Date(ts);
  return t.toDateString() === d.toDateString() ? timeStr(ts) : t.getDate() + "/" + (t.getMonth()+1) + " " + timeStr(ts); }
/* الأثر النقدي الفعلي للحركة: البيع/الشراء الآجل لا يحرك الخزينة، والتسديدات هي ما يحركها */
function cashEffect(m) { return m.cashAmount != null ? m.cashAmount : m.amount; }
function balance() { return db.moves.reduce((s, m) => s + cashEffect(m), 0); }
function toast(msg) {
  $("toast").innerHTML = "<span></span>";
  $("toast").firstChild.textContent = msg;
  clearTimeout(toast._t);
  toast._t = setTimeout(() => { $("toast").innerHTML = ""; }, 2500);
}
function esc(s) { return String(s).replace(/[&<>"]/g, c => ({ "&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;" }[c])); }

/* ---------- التنقل ---------- */
document.querySelectorAll("#bottomnav button").forEach(b => {
  b.onclick = () => {
    document.querySelectorAll("#bottomnav button").forEach(x => x.classList.remove("active"));
    document.querySelectorAll(".screen").forEach(x => x.classList.remove("active"));
    b.classList.add("active");
    $("screen-" + b.dataset.screen).classList.add("active");
    renderAll();
  };
});

/* ---------- المنتجات ---------- */
/* تطبيع محافظ: يزيل مسافات الأطراف فقط. تحويل الأرقام العربية للقيم الرقمية بالكامل فقط.
   لا توحيد أحرف ولا إزالة مسافات داخلية: Code128/39 حساسة للحالة والمحتوى */
function normCode(c) {
  /* إزالة المحارف غير المرئية (علامات اتجاه وفواصل صفرية العرض من النصوص المنسوخة)
     قبل أي معالجة: لا تغير أي محتوى مرئي، وتمنع فشل مطابقة رقم منسوخ من واتساب */
  const t = String(c == null ? "" : c)
    .replace(/[\u200B-\u200F\u202A-\u202E\u2060-\u2069\uFEFF]/g, "")
    .trim();
  const conv = t
    .replace(/[٠-٩]/g, d => "٠١٢٣٤٥٦٧٨٩".indexOf(d))
    .replace(/[۰-۹]/g, d => "۰۱۲۳۴۵۶۷۸۹".indexOf(d));
  return /^[0-9]+$/.test(conv) ? conv : t;
}
/* تكافؤ مثبت فقط: UPC-A (12 رقم بتحقق صحيح) يساوي EAN-13 (0 + نفس الأرقام بتحقق صحيح) */
function eanUpcCanon(c) {
  if (!/^\d{12,13}$/.test(c)) return null;
  const digits = c.length === 13 ? c : "0" + c;
  let sum = 0;
  for (let i = 0; i < 12; i++) sum += (+digits[i]) * (i % 2 ? 3 : 1);
  if ((10 - (sum % 10)) % 10 !== +digits[12]) return null;
  return c.length === 13 ? (c[0] === "0" ? c.slice(1) : c) : c;
}
function codesMatch(a, b) {
  a = normCode(a); b = normCode(b);
  if (!a || !b) return false;
  if (a === b) return true;
  const ca = eanUpcCanon(a), cb = eanUpcCanon(b);
  return !!(ca && cb && ca === cb);
}
function findByBarcode(code) {
  const matches = db.products.filter(p => p.barcode && codesMatch(p.barcode, code));
  return matches.length === 1 ? matches[0] : null;
}
function findBarcodeCollisions(code) {
  return db.products.filter(p => !p.archived && p.barcode && codesMatch(p.barcode, code));
}
function minOf(p) { return p.minStock != null ? p.minStock : 5; }
function isLow(p) { return p.stock <= minOf(p); }
/* هامش الربح للصنف الواحد: فرق سعر البيع عن الشراء (يظهر فقط لو البيع أعلى من الشراء) */
function marginTxt(p) {
  const d = Math.round((p.sell || 0) - (p.buy || 0));
  if (!d) return "";
  return d > 0 ? " · ربح " + fmt(d) + " ج" : " · خسارة " + fmt(-d) + " ج";
}
function renderProducts() {
  const q = $("prod-search").value.trim();
  const list = db.products.filter(p => !p.archived && (!q || p.name.includes(q) || (p.barcode && p.barcode.includes(q))));
  const arch = db.products.filter(p => p.archived && (!q || p.name.includes(q) || (p.barcode && p.barcode.includes(q))));
  const el = $("prod-list");
  if (!list.length) { el.innerHTML = '<div class="empty">لا توجد أصناف. أضف أول صنف.</div>'; return; }
  el.innerHTML = list.map(p => {
    const low = isLow(p);
    return `<div class="item" data-id="${p.id}">
      <div class="l1"><b>${esc(p.name)}</b><span class="${low ? "low" : ""}">${qtyFmt(p.stock)} ${unitName(p.unit)}</span></div>
      <div class="l2"><span>بيع ${fmt(p.sell)} | شراء ${fmt(p.buy)}${marginTxt(p)}</span><span>${p.barcode ? "𝄜 " + esc(p.barcode) : ""}</span></div>
    </div>`;
  }).join("") + arch.map(p =>
    `<div class="item" data-id="${p.id}" style="opacity:.6">
      <div class="l1"><b>${esc(p.name)}</b><span>مؤرشف — ${qtyFmt(p.stock)} ${unitName(p.unit)}</span></div>
      <div class="l2"><span>غير ظاهر في البيع</span></div>
    </div>`).join("");
  el.querySelectorAll(".item").forEach(it => it.onclick = () => openProductForm(it.dataset.id));
}
function openProductForm(id) {
  editingId = id || null;
  const p = id ? db.products.find(x => x.id === id) : null;
  $("prod-form-title").textContent = p ? "تعديل صنف" : "إضافة صنف";
  $("pf-name").value = p ? p.name : "";
  $("pf-barcode").value = p && p.barcode ? p.barcode : (openProductForm._barcode || "");
  $("pf-unit").value = p ? p.unit : "piece";
  $("pf-buy").value = p ? fmt(p.buy) : "";
  $("pf-sell").value = p ? fmt(p.sell) : "";
  $("pf-stock").value = p ? qtyFmt(p.stock) : "";
  $("pf-min").value = p && p.minStock != null ? qtyFmt(p.minStock) : "";
  $("pf-delete").style.display = p && !p.archived ? "block" : "none";
  $("pf-unarchive").style.display = p && p.archived ? "block" : "none";
  openModal("modal-product");
  openProductForm._barcode = null;
}
$("prod-add-open").onclick = () => openProductForm(null);
$("prod-search").oninput = renderProducts;
$("pf-save").onclick = () => {
  const name = $("pf-name").value.trim();
  if (!name) return toast("اكتب اسم الصنف");
  const barcode = normCode($("pf-barcode").value);
  if (barcode) {
    const other = db.products.find(p => p.barcode && codesMatch(p.barcode, barcode) && p.id !== editingId);
    if (other) return toast("الباركود مسجل لصنف آخر: " + other.name);
  }
  const unit = $("pf-unit").value;
  const buy = parseMoney($("pf-buy").value);
  const sell = parseMoney($("pf-sell").value);
  const rawStock = $("pf-stock").value.trim();
  if (unit === "piece" && rawStock !== "" && parseFloat(normDigits(rawStock)) % 1 !== 0) return toast("كمية القطعة لازم تكون عدد صحيح");
  const stock = rawStock === "" ? 0 : parseQty(rawStock, unit);
  if (buy === null || buy < 0 || sell === null || sell < 0) return toast("راجع الأسعار");
  if (stock === null || stock < 0) return toast("راجع الكمية");
  const rawMin = $("pf-min").value.trim();
  const minStock = rawMin === "" ? null : (parseFloat(normDigits(rawMin)) === 0 ? 0 : parseQty(rawMin, unit));
  if (rawMin !== "" && (minStock === null || minStock < 0)) return toast("راجع حد التنبيه");
  const data = { name, barcode, unit, buy, sell, stock, minStock };
  if (!mutate(() => {
    if (editingId) {
      Object.assign(db.products.find(p => p.id === editingId), data);
    } else {
      db.products.push(Object.assign({ id: uid() }, data));
    }
  })) return;
  closeModals(); renderAll(); toast("تم الحفظ");
};
$("pf-delete").onclick = () => {
  if (!editingId) return;
  const p = db.products.find(x => x.id === editingId);
  if (!p) return;
  const referenced = db.moves.some(m => (m.items || []).some(it => it.id === editingId));
  if (referenced) {
    /* أرشفة وليس حذفا: للصنف فواتير سابقة، والمرتجعات والتقارير تعتمد على وجوده */
    if (!confirm("الصنف له فواتير سابقة. سيُؤرشف (يختفي من البيع والبحث) بدل الحذف حتى تظل الفواتير والمرتجعات مضبوطة. متابعة؟")) return;
    if (!mutate(() => { p.archived = true; })) return;
    closeModals(); renderAll(); toast("تمت أرشفة الصنف");
  } else {
    if (!confirm("حذف الصنف نهائيا؟")) return;
    if (!mutate(() => { db.products = db.products.filter(x => x.id !== editingId); })) return;
    closeModals(); renderAll(); toast("تم الحذف");
  }
};
$("pf-unarchive").onclick = () => {
  const p = db.products.find(x => x.id === editingId);
  if (!p) return;
  if (!mutate(() => { p.archived = false; })) return;
  closeModals(); renderAll(); toast("تم إلغاء الأرشفة");
};

/* ---------- إضافة مخزون ---------- */
function openRestock(id) {
  restockId = id;
  const p = db.products.find(x => x.id === id);
  $("rs-title").textContent = "إضافة مخزون: " + p.name;
  $("rs-qty").value = ""; $("rs-cost").value = ""; $("rs-paid").checked = true;
  openModal("modal-restock");
}
$("rs-paid").onchange = () => {
  $("rs-credit-box").style.display = $("rs-paid").checked ? "none" : "";
  $("rs-kind").onchange();
};
$("rs-kind").onchange = () => {
  const credit = $("rs-kind").value === "credit" && !$("rs-paid").checked;
  $("rs-party").style.display = credit ? "" : "none";
  $("rs-upfront").style.display = credit ? "" : "none";
};
$("rs-save").onclick = () => {
  const p = db.products.find(x => x.id === restockId);
  const qty = parseQty($("rs-qty").value, p.unit);
  if (!qty) return toast("اكتب كمية صحيحة");
  const cost = $("rs-cost").value.trim() === "" ? 0 : parseMoney($("rs-cost").value);
  if (cost === null || cost < 0) return toast("راجع التكلفة");
  const paidCash = $("rs-paid").checked;
  const creditKind = !paidCash && $("rs-kind").value === "credit";
  const party = ($("rs-party").value || "").trim().replace(/\s+/g, " ");
  if (cost > 0 && creditKind && !party) return toast("اكتب اسم المورد للشراء الآجل");
  let upfront = 0;
  if (cost > 0 && creditKind && $("rs-upfront").value.trim() !== "") {
    upfront = parseMoney($("rs-upfront").value);
    if (upfront === null || upfront < 0) return toast("راجع الدفعة المقدمة");
    if (upfront > cost) return toast("الدفعة المقدمة أكبر من التكلفة");
  }
  if (!mutate(() => {
    p.stock = Math.round((p.stock + qty) * 1000) / 1000;
    if (cost > 0 && paidCash) {
      p.buy = Math.round(cost / qty);
      db.moves.push({ id: uid(), ts: Date.now(), type: "purchase", amount: -cost,
        note: "شراء " + qtyFmt(qty) + " " + unitName(p.unit) + " " + p.name });
    } else if (cost > 0 && creditKind) {
      /* شراء آجل: المخزون يزيد والخزينة لا تتحرك إلا بالدفعة المقدمة ثم التسديدات الفعلية */
      p.buy = Math.round(cost / qty);
      const mv = { id: uid(), ts: Date.now(), type: "purchase", amount: -cost,
        note: "شراء " + qtyFmt(qty) + " " + unitName(p.unit) + " " + p.name + " (آجل — " + party + ")" };
      const debt = { id: uid(), ts: Date.now(), kind: "purchase", party, kept: cost, paid: upfront, refId: mv.id };
      db.debts.push(debt);
      mv.cashAmount = -upfront;
      mv.credit = { debtId: debt.id, party };
      db.moves.push(mv);
    }
    /* غير المدفوع "بدون دين": مخزون فقط بلا حركة ولا دَين — نفس سلوك 1.6 المحفوظ */
  })) return;
  $("rs-party").value = ""; $("rs-upfront").value = "";
  closeModals(); renderAll(); toast("تمت الإضافة");
};

/* ---------- البيع ---------- */
function renderSaleSearch() {
  const q = $("sale-search").value.trim();
  const el = $("sale-results");
  if (!q) { el.innerHTML = ""; return; }
  const list = db.products.filter(p => !p.archived && (p.name.includes(q) || (p.barcode && p.barcode.includes(q)))).slice(0, 8);
  el.innerHTML = list.map(p => `<div class="item" data-id="${p.id}">
    <div class="l1"><b>${esc(p.name)}</b><span>${fmt(p.sell)} ج</span></div>
    <div class="l2"><span>المتاح: ${qtyFmt(p.stock)} ${unitName(p.unit)}</span></div></div>`).join("")
    || '<div class="empty">لا يوجد صنف بهذا الاسم</div>';
  el.querySelectorAll(".item").forEach(it => it.onclick = () => {
    addToCart(it.dataset.id);
    $("sale-search").value = ""; renderSaleSearch();
  });
}
$("sale-search").oninput = renderSaleSearch;
function addToCart(id, scanned) {
  const p = db.products.find(x => x.id === id);
  if (!p) return;
  const line = cart.find(l => l.id === id);
  if (line) line.qty = p.unit === "piece" ? line.qty + 1 : line.qty + 1;
  else cart.push({ id, qty: 1, price: p.sell });
  renderCart();
  if (scanned) toast("أُضيف: " + p.name);
}
function renderCart() {
  const el = $("cart");
  if (!cart.length) { el.innerHTML = '<div class="empty">الفاتورة فارغة</div>'; $("cart-total").textContent = "0"; return; }
  el.innerHTML = cart.map((l, i) => {
    const p = db.products.find(x => x.id === l.id);
    if (!p) return "";
    const left = Math.round((p.stock - l.qty) * 1000) / 1000;
    return `<div class="item"><div class="l1"><b>${esc(p.name)}</b><span>${fmt(Math.round(l.qty * l.price))} ج</span></div>
    <div class="l2"><div class="qty-ctl">
      <button data-a="dec" data-i="${i}">−</button>
      <input type="text" inputmode="decimal" value="${l.qty}" data-i="${i}">
      <button data-a="inc" data-i="${i}">+</button>
    </div><span><input class="price-edit" type="text" inputmode="decimal" value="${fmt(l.price)}" data-p="${i}" title="سعر البيع في هذه الفاتورة"> ج / ${unitName(p.unit)}</span></div>
    <div class="l2"><span>هيتبقى بعد البيع ده: <b class="${left <= 5 ? "low" : ""}">${qtyFmt(left)} ${unitName(p.unit)}</b> (المتاح الآن ${qtyFmt(p.stock)})</span></div></div>`;
  }).join("");
  el.querySelectorAll("button[data-a]").forEach(b => b.onclick = () => {
    const l = cart[+b.dataset.i];
    const p = db.products.find(x => x.id === l.id);
    const step = p && p.unit === "piece" ? 1 : 1;
    l.qty += b.dataset.a === "inc" ? step : -step;
    if (l.qty <= 0) cart.splice(+b.dataset.i, 1);
    renderCart();
  });
  el.querySelectorAll("input[data-i]").forEach(inp => inp.onchange = () => {
    const i = +inp.dataset.i;
    const p = db.products.find(x => x.id === cart[i].id);
    const v = parseQty(inp.value, p ? p.unit : "piece");
    if (!v) cart.splice(i, 1); else cart[i].qty = v;
    renderCart();
  });
  /* تعديل سعر السطر في الفاتورة الحالية فقط — لا يغير سعر الصنف المسجل */
  el.querySelectorAll("input[data-p]").forEach(inp => inp.onchange = () => {
    const v = parseMoney(inp.value);
    if (v === null || v < 0) { toast("سعر غير صحيح"); renderCart(); return; }
    cart[+inp.dataset.p].price = v;
    renderCart();
  });
  $("cart-total").textContent = fmt(Math.round(cart.reduce((s, l) => s + l.qty * l.price, 0)));
}
$("sale-credit").onchange = () => {
  const on = $("sale-credit").checked;
  $("sale-party").style.display = on ? "" : "none";
  $("sale-upfront").style.display = on ? "" : "none";
  if (on) $("sale-party").focus();
};
$("sale-confirm").onclick = () => {
  if (sellingNow) return;
  if (!cart.length) return toast("الفاتورة فارغة");
  for (const l of cart) {
    const p = db.products.find(x => x.id === l.id);
    if (p && p.stock < l.qty) {
      if (!confirm(p.name + ": المخزون " + qtyFmt(p.stock) + " فقط والمطلوب " + qtyFmt(l.qty) + ". تسجيل البيع بالسالب؟")) return;
    }
  }
  sellingNow = true;
  try {
    const total = Math.round(cart.reduce((s, l) => s + l.qty * l.price, 0));
    /* كتابة واحدة متزامنة مع استرجاع عند الفشل: المخزون والفاتورة والخزينة يتسجلوا معا أو لا يتسجلوا */
    const creditOn = $("sale-credit").checked;
    const party = ($("sale-party").value || "").trim().replace(/\s+/g, " ");
    if (creditOn && !party) { sellingNow = false; return toast("اكتب اسم العميل للبيع الآجل"); }
    let upfront = 0;
    if (creditOn && $("sale-upfront").value.trim() !== "") {
      upfront = parseMoney($("sale-upfront").value);
      if (upfront === null || upfront < 0) { sellingNow = false; return toast("راجع الدفعة المقدمة"); }
      if (upfront > total) { sellingNow = false; return toast("الدفعة المقدمة أكبر من إجمالي الفاتورة"); }
    }
    if (!mutate(() => {
      const items = cart.map(l => {
        const p = db.products.find(x => x.id === l.id);
        p.stock = Math.round((p.stock - l.qty) * 1000) / 1000;
        return { id: l.id, name: p.name, qty: l.qty, price: l.price, cost: p.buy, left: p.stock };
      });
      const mv = { id: uid(), ts: Date.now(), type: "sale", amount: total,
        note: "فاتورة " + items.length + " صنف", items };
      if (creditOn) {
        /* بيع آجل: المخزون يقل والربح يُحسب، والخزينة لا تتحرك إلا بالدفعة المقدمة والتسديدات الفعلية */
        const debt = { id: uid(), ts: Date.now(), kind: "sale", party, kept: total, paid: upfront, refId: mv.id };
        db.debts.push(debt);
        mv.cashAmount = upfront;
        mv.credit = { debtId: debt.id, party };
        if (upfront > 0) mv.note += " — دفع مقدما " + fmt(upfront) + " ج";
      }
      db.moves.push(mv);
      cart = [];
    })) return;
    $("sale-party").value = ""; $("sale-upfront").value = ""; $("sale-credit").checked = false;
    $("sale-party").style.display = "none"; $("sale-upfront").style.display = "none";
    renderAll();
    toast(creditOn ? "تم تسجيل البيع آجل: " + fmt(total) + " ج على " + party + (upfront ? " (قبض " + fmt(upfront) + " ج مقدما)" : "")
                   : "تم تسجيل البيع: " + fmt(total) + " ج");
  } finally { sellingNow = false; }
};

/* ---------- الخزينة ---------- */
function openCash(mode) {
  cashMode = mode;
  $("cm-title").textContent = mode === "in" ? "إيداع في الخزينة" : "سحب من الخزينة";
  $("cm-amount").value = ""; $("cm-note").value = "";
  openModal("modal-cash");
}
$("cash-in-open").onclick = () => openCash("in");
$("cash-out-open").onclick = () => openCash("out");
$("cm-save").onclick = () => {
  const amt = parseMoney($("cm-amount").value);
  if (!amt || amt <= 0) return toast("اكتب مبلغ صحيح");
  if (!mutate(() => {
    db.moves.push({ id: uid(), ts: Date.now(), type: cashMode,
      amount: cashMode === "in" ? amt : -amt,
      note: $("cm-note").value.trim() || (cashMode === "in" ? "إيداع" : "سحب") });
  })) return;
  closeModals(); renderAll(); toast("تم التسجيل");
};
const MOVE_LABEL = { sale: "بيع", purchase: "شراء", preturn: "مرتجع شراء", expense: "مصروف", in: "إيداع", out: "سحب", return: "مرتجع", settle: "تسديد" };
function renderMoves() {
  const el = $("moves-list");
  const list = db.moves.slice().sort((a, b) => b.ts - a.ts).slice(0, 60);
  if (!list.length) { el.innerHTML = '<div class="empty">لا توجد حركات بعد</div>'; return; }
  el.innerHTML = list.map(m => {
    const leftLabel = (m.type === "return" || m.type === "preturn") ? "المخزون بعد الإرجاع" : "المتبقي الفعلي بعد البيع";
    const items = (m.items || []).map(it =>
      `<div class="l2"><span>${esc(it.name)} ×${qtyFmt(it.qty)}</span><span>${leftLabel}: <b class="${it.left <= 5 ? "low" : ""}">${qtyFmt(it.left)}</b></span></div>`).join("");
    const creditInfo = m.credit ? (() => {
      const d = db.debts.find(x => x.id === m.credit.debtId);
      const left = d ? Math.max(0, d.kept - d.paid) : 0;
      return `<div class="l2"><span>آجل — ${esc(m.credit.party)}: ${left > 0 ? "المتبقي <b>" + fmt(left) + " ج</b>" : "سُدد بالكامل"}</span></div>`;
    })() : "";
    return `<div class="item"><div class="l1">
    <span>${MOVE_LABEL[m.type] || m.type} — ${esc(m.note)}</span>
    <b class="${m.amount >= 0 ? "pos" : "neg"}">${m.amount >= 0 ? "+" : ""}${fmt(m.amount)}</b></div>
    ${items}${creditInfo}<div class="l2"><span>${dateStr(m.ts)}${m.returnedFull ? " — تم إرجاعها بالكامل" : ""}</span><span>${m.type === "sale" ? `<button class="btn" data-share="${m.id}" style="padding:4px 10px;font-size:13px">مشاركة</button> <button class="btn" data-edit="${m.id}" style="padding:4px 10px;font-size:13px">تعديل</button> ` : ""}${returnableQty(m) > 0 ? `<button class="btn danger" data-ret="${m.id}" style="padding:4px 10px;font-size:13px">مرتجع</button>` : ""}</span></div></div>`;
  }).join("");
  el.querySelectorAll("[data-ret]").forEach(b => b.onclick = () => openReturn(b.dataset.ret));
  el.querySelectorAll("[data-edit]").forEach(b => b.onclick = () => openEditSale(b.dataset.edit));
  el.querySelectorAll("[data-share]").forEach(b => b.onclick = () => shareReceipt(b.dataset.share));
}
/* مشاركة فاتورة العميل كنص — بضغطة المستخدم فقط عبر ورقة مشاركة النظام */
function shareReceipt(id) {
  const m = db.moves.find(x => x.id === id);
  if (!m || m.type !== "sale") return;
  const kept = (m.items || []).map(it => ({ it, kq: Math.round((it.qty - (it.ret || 0)) * 1000) / 1000 })).filter(x => x.kq > 0);
  const lines = kept.map(({ it, kq }) =>
    escPlain(it.name) + " — " + qtyFmt(kq) + " × " + fmt(it.price) + " = " + fmt(Math.round(it.price * kq)) + " ج");
  const keptTotal = kept.reduce((sum, { it, kq }) => sum + Math.round(it.price * kq), 0);
  const hadRet = (m.items || []).some(it => (it.ret || 0) > 0);
  let creditLine = "";
  if (m.credit) {
    const d = db.debts.find(x => x.id === m.credit.debtId);
    const left = d ? Math.max(0, d.kept - d.paid) : 0;
    creditLine = left > 0 ? "\nآجل — المتبقي على العميل: " + fmt(left) + " ج" : "\n(فاتورة آجلة سُددت بالكامل)";
  }
  const text = "ابوباشا للمنظفات\nفاتورة " + dateStr(m.ts) + "\n" +
    lines.join("\n") + "\nالإجمالي: " + fmt(keptTotal) + " ج" +
    (hadRet ? "\n(بعد خصم مرتجع سابق)" : "") +
    (m.returnedFull ? "\n(تم إرجاعها بالكامل)" : "") + creditLine;
  if (bridge) bridge.shareText(text);
  else if (navigator.clipboard) { navigator.clipboard.writeText(text); toast("تم نسخ الفاتورة"); }
}
function escPlain(x) { return String(x); }
/* كمية قابلة للإرجاع متبقية في فاتورة بيع (مع مراعاة مرتجعات سابقة جزئية) */
function returnableQty(m) {
  if (m.type !== "sale") return 0;
  return (m.items || []).reduce((sum, it) => sum + Math.max(0, it.qty - (it.ret || 0)), 0);
}

/* ---------- تعديل فاتورة بيع ----------
   يعدّل الكميات والأسعار ويحذف سطورا من فاتورة مسجلة، مع تسوية المخزون بالفرق
   والخزينة بالإجمالي الجديد، ذريا عبر mutate. قيود: لا كمية أقل من المُرجع من السطر،
   ولا تعديل لسطر صنفه غير موجود (أرشفته تعمل: المخزون يسوّى على نفس الـ SKU) */
let editSaleId = null;
function openEditSale(id) {
  const m = db.moves.find(x => x.id === id);
  if (!m || m.type !== "sale") return;
  /* فاتورة أُرجعت بالكامل: مبلغها رُدّ للعميل فعلا، وأي تعديل يعيد كتابة تاريخ مالي منته */
  if ((m.items || []).length && (m.items || []).every(it => (it.ret || 0) >= it.qty))
    return toast("الفاتورة مرتجعة بالكامل — لا يمكن تعديلها");
  editSaleId = id;
  $("es-title").textContent = "تعديل فاتورة " + fmt(m.amount) + " ج — " + dateStr(m.ts);
  $("es-lines").innerHTML = (m.items || []).map((it, i) => {
    const p = db.products.find(x => x.id === it.id);
    return `<div class="es-line" data-line="${i}">
      <div class="l2"><b>${esc(it.name)}</b><button class="btn danger" data-esdel="${i}" style="padding:4px 10px;font-size:13px">حذف السطر</button></div>
      <div class="l2"><span>الكمية${p ? " (المتاح الآن " + qtyFmt(p.stock) + " " + unitName(p.unit) + ")" : ""}${it.ret ? " — مُرجع منها " + qtyFmt(it.ret) : ""}</span>
        <input type="text" inputmode="decimal" data-esq="${i}" value="${qtyFmt(it.qty)}" style="width:80px"></div>
      <div class="l2"><span>سعر البيع في الفاتورة</span>
        <input type="text" inputmode="decimal" data-esp="${i}" value="${fmt(it.price)}" style="width:80px"></div>
    </div>`;
  }).join("");
  document.querySelectorAll("[data-esdel]").forEach(b => b.onclick = () => {
    const line = document.querySelector('[data-line="' + b.dataset.esdel + '"]');
    if (line) line.style.display = "none";
    b.dataset.deleted = "1";
  });
  openModal("modal-esale");
}
$("es-save").onclick = () => {
  const m = db.moves.find(x => x.id === editSaleId);
  if (!m) { closeModals(); return; }
  const edits = [];
  const removed = [];
  let bad = null;
  (m.items || []).forEach((it, i) => {
    const delBtn = document.querySelector('[data-esdel="' + i + '"]');
    if (delBtn && delBtn.dataset.deleted) {
      const p = db.products.find(x => x.id === it.id);
      if (!p) { bad = "الصنف \"" + it.name + "\" غير موجود في الأصناف — أعد إضافته (أو استرجعه من الأرشيف) ثم عدّل الفاتورة"; return; }
      removed.push({ it, p });
      return;
    }
    const p = db.products.find(x => x.id === it.id);
    const q = parseQty(document.querySelector('[data-esq="' + i + '"]').value, p ? p.unit : "piece");
    const price = parseMoney(document.querySelector('[data-esp="' + i + '"]').value);
    if (!q) { bad = "راجع كمية سطر " + it.name; return; }
    if (price === null || price < 0) { bad = "راجع سعر سطر " + it.name; return; }
    if (it.ret && q < it.ret) { bad = it.name + ": لا يمكن تقليل الكمية عن المُرجع (" + qtyFmt(it.ret) + ")"; return; }
    if (!p) { bad = "الصنف \"" + it.name + "\" غير موجود في الأصناف — أعد إضافته (أو استرجعه من الأرشيف) ثم عدّل الفاتورة"; return; }
    edits.push({ it, p, q, price });
  });
  if (bad) return toast(bad);
  if (!edits.length) return toast("لا يمكن تفريغ الفاتورة — استخدم المرتجع بدل حذف كل السطور");
  const over = edits.find(({ p, q, it }) => p.stock + it.qty - q < 0);
  if (over && !confirm(over.it.name + ": المتاح بعد التسوية سيصبح بالسالب. متابعة؟")) return;
  const debt0 = m.credit ? db.debts.find(d => d.id === m.credit.debtId) : null;
  const keptNew = edits.reduce((sum, { it, q, price }) => sum + Math.round(price * (q - (it.ret || 0))), 0);
  const excess0 = debt0 ? debt0.paid - keptNew : 0;
  const runEdit = cashOut => {
  if (!mutate(() => {
    let total = 0;
    const items = edits.map(({ it, p, q, price }) => {
      p.stock = Math.round((p.stock + it.qty - q) * 1000) / 1000;
      const ret = it.ret || 0;
      /* الإجمالي = قيمة المتبقي بالسعر الحالي + ما رُدّ فعلا تاريخيا، فتبقى الخزينة
         مضبوطة قرشا بقرش حتى لو أُعيد تسعير فاتورة عليها مرتجع جزئي سابق */
      total += Math.round(price * (q - ret)) + (it.retAmt || 0);
      /* أساس المرتجعات القادمة: المتبقي بالسعر الجديد؛ المرتجعات السابقة تبقى بسعرها التاريخي */
      return Object.assign({}, it, { qty: q, price, left: p.stock,
        retBasisAmt: Math.round(price * (q - ret)), retAmtPost: 0,
        retProfitBasis: Math.round((price - it.cost) * (q - ret)), retProfitPost: 0 });
    });
    /* السطر المحذوف يعيد للمخزون الجزء المباع فعليا، ويُبقي مردوده التاريخي ضمن الإجمالي */
    removed.forEach(({ it, p }) => {
      const back = Math.round((it.qty - (it.ret || 0)) * 1000) / 1000;
      if (back > 0) p.stock = Math.round((p.stock + back) * 1000) / 1000;
      total += it.retAmt || 0;
    });
    m.items = items;
    m.amount = total;
    /* فاتورة آجلة: الدَين يتبع قيمة المتبقي بالسعر الحالي. الفرق المستحق للعميل
       لا يغادر الخزينة إلا باختيار صريح؛ وإلا يبقى رصيدا له في الآجل */
    if (m.credit) {
      const debt = db.debts.find(d => d.id === m.credit.debtId);
      if (debt) {
        debt.kept = keptNew;
        if (excess0 > 0 && cashOut) {
          debt.paid = debt.kept;
          db.moves.push({ id: uid(), ts: Date.now(), type: "out", amount: -excess0,
            note: "رد فرق للعميل " + debt.party + " بعد تعديل فاتورة آجل" });
        }
      }
    }
    if (!/\(معدلة\)$/.test(m.note || "")) m.note = (m.note || "فاتورة") + " (معدلة)";
  })) return;
    closeModals(); renderAll();
    toast("تم تعديل الفاتورة وتسوية المخزون والخزينة" + (excess0 > 0 && !cashOut ? " — الفرق رصيد للعميل في الآجل" : ""));
  };
  if (m.credit) {
    if (excess0 > 0) return askCashChoice({
      title: "فرق مستحق للعميل " + debt0.party,
      msg: "بعد التعديل يصبح المدفوع أكبر من قيمة الفاتورة بـ " + fmt(excess0) + " ج. هل رددت له الفرق نقدا فعلا؟",
      cashLabel: "نعم، رددته نقدا — خصم " + fmt(excess0) + " ج من الخزينة",
      creditLabel: "لم أرده — يبقى رصيدا للعميل في الآجل"
    }, c => { if (c === null) return; runEdit(c); });
    return runEdit(false);
  }
  /* فاتورة نقدية: تغيير الإجمالي = تحريك نقد مسجل. يُعرض بمبلغه واتجاهه قبل الحفظ، أو تُلغى العملية */
  const totalNew0 = edits.reduce((sum, { it, q, price }) => sum + Math.round(price * (q - (it.ret || 0))) + (it.retAmt || 0), 0)
    + removed.reduce((sum, { it }) => sum + (it.retAmt || 0), 0);
  const cashDelta = totalNew0 - m.amount;
  if (cashDelta !== 0) return askCashChoice({
    title: "تأثير التعديل على الخزينة",
    msg: cashDelta < 0
      ? "التعديل قلّل إجمالي الفاتورة. سيُسجل خصم " + fmt(-cashDelta) + " ج من الخزينة — أي أنك رددت الفرق للعميل نقدا فعلا."
      : "التعديل زاد إجمالي الفاتورة. سيُسجل دخول " + fmt(cashDelta) + " ج في الخزينة — أي أن العميل دفع لك الفرق نقدا فعلا.",
    cashLabel: "تأكيد — النقد تحرك فعلا بهذا المبلغ"
  }, c => { if (c === null) return; runEdit(false); });
  runEdit(false);
};

/* ---------- المرتجعات ----------
   قواعد صارمة: الإرجاع فقط من فاتورة بيع أصلية، بحد أقصى الكمية الأصلية لكل سطر
   ناقص ما أُرجع سابقا. مبلغ المرتجع = نفس سعر البيع المسجل في الفاتورة، والتكلفة
   المحفوظة تستخدم لعكس الربح بدقة. كل التغييرات (علم الإرجاع + المخزون + حركة الخزينة)
   تتم داخل mutate واحدة فتُحفظ معا أو تُلغى معا. */
let returnId = null;
function openReturn(id) {
  const m = db.moves.find(x => x.id === id);
  if (!m || m.type !== "sale" || returnableQty(m) <= 0) return;
  returnId = id;
  $("ret-title").textContent = "مرتجع فاتورة " + fmt(m.amount) + " ج — " + dateStr(m.ts);
  $("ret-lines").innerHTML = (m.items || []).map((it, i) => {
    const avail = Math.max(0, it.qty - (it.ret || 0));
    const step = 1;
    return `<div class="es-line"><div class="l2"><b>${esc(it.name)}</b><span>${fmt(it.price)} ج</span></div>
      <div class="l2"><span>المتاح للإرجاع: ${qtyFmt(avail)}</span>
      <input type="text" inputmode="decimal" value="" placeholder="0" data-rl="${i}" style="width:80px"></div></div>`;
  }).join("");
  openModal("modal-return");
}
$("ret-save").onclick = () => {
  const m = db.moves.find(x => x.id === returnId);
  if (!m) { closeModals(); return; }
  const picks = [];
  let bad = false;
  document.querySelectorAll("[data-rl]").forEach(inp => {
    const it = m.items[+inp.dataset.rl];
    const avail = Math.max(0, it.qty - (it.ret || 0));
    const unit = (db.products.find(x => x.id === it.id) || {}).unit || "piece";
    let q = inp.value.trim() === "" ? 0 : parseFloat(normDigits(inp.value));
    if (isNaN(q)) { bad = true; return; }
    q = unit === "piece" ? Math.round(q) : Math.round(q * 1000) / 1000;
    if (q < 0 || q > avail) bad = true;
    else if (q > 0) picks.push({ it, q });
  });
  if (bad) return toast("كمية مرتجع أكبر من المتاح في الفاتورة");
  if (!picks.length) { closeModals(); return; }
  /* لا مرتجع بصنف غير موجود: إما يُسترجع من الأرشيف أو يُعاد تسجيله، ولا يُتخطى المخزون بصمت */
  for (const { it } of picks) {
    if (!db.products.find(x => x.id === it.id)) {
      closeModals();
      return toast("الصنف \"" + it.name + "\" غير موجود في الأصناف — أعد إضافته (أو استرجعه من الأرشيف) ثم سجل المرتجع");
    }
  }
  const retCalc = (it, q) => {
    const newRet = Math.round(((it.ret || 0) + q) * 1000) / 1000;
    const isFinal = newRet === it.qty;
    /* التقريب: الجزء الأخير من كل سطر = إجمالي السطر الأصلي ناقص ما أُرجع سابقا،
       فيتساوى مجموع المرتجعات مع الفاتورة قرشا بقرش حتى مع كسور الكميات والأسعار */
    /* لو الفاتورة عُدلت: الأساس هو قيمة المتبقي بسعر التعديل، وما رُدّ قبل التعديل لا يُعاد تسعيره */
    const hasBasis = it.retBasisAmt != null;
    const lineRefund = isFinal
      ? (hasBasis ? it.retBasisAmt - (it.retAmtPost || 0) : Math.round(it.price * it.qty) - (it.retAmt || 0))
      : Math.round(it.price * q);
    const lineProfit = isFinal
      ? (hasBasis ? it.retProfitBasis - (it.retProfitPost || 0) : Math.round((it.price - it.cost) * it.qty) - (it.retProfit || 0))
      : Math.round((it.price - it.cost) * q);
    return { newRet, hasBasis, lineRefund, lineProfit };
  };
  const total0 = picks.reduce((sum, { it, q }) => sum + retCalc(it, q).lineRefund, 0);
  const debt0 = m.credit ? db.debts.find(d => d.id === m.credit.debtId) : null;
  const keptNew = debt0 ? Math.max(0, debt0.kept - total0) : 0;
  const excess0 = debt0 ? debt0.paid - keptNew : 0;
  const runRet = cashOut => {
  if (!mutate(() => {
    let total = 0;
    const items = picks.map(({ it, q }) => {
      const { newRet, hasBasis, lineRefund, lineProfit } = retCalc(it, q);
      it.ret = newRet;
      it.retAmt = (it.retAmt || 0) + lineRefund;
      it.retProfit = (it.retProfit || 0) + lineProfit;
      if (hasBasis) { it.retAmtPost = (it.retAmtPost || 0) + lineRefund; it.retProfitPost = (it.retProfitPost || 0) + lineProfit; }
      total += lineRefund;
      const p = db.products.find(x => x.id === it.id);
      p.stock = Math.round((p.stock + q) * 1000) / 1000;
      return { id: it.id, name: it.name, qty: q, price: it.price, cost: it.cost, left: p.stock, profit: lineProfit };
    });
    m.returnedFull = returnableQty(m) <= 0;
    const rmv = { id: uid(), ts: Date.now(), type: "return", amount: -total,
      note: "مرتجع فاتورة " + dateStr(m.ts), items, refId: m.id };
    if (m.credit) {
      /* مرتجع بيع آجل: يخصم من الدَين. رد النقد للعميل فقط باختيار صريح، وإلا رصيد له */
      const debt = db.debts.find(d => d.id === m.credit.debtId);
      if (debt) {
        debt.kept = keptNew;
        rmv.cashAmount = excess0 > 0 && cashOut ? -excess0 : 0;
        if (excess0 > 0 && cashOut) debt.paid = debt.kept;
      } else rmv.cashAmount = 0;
    }
    db.moves.push(rmv);
  })) return;
    closeModals(); renderAll();
    toast("تم تسجيل المرتجع وإرجاع الكميات للمخزون" + (excess0 > 0 && !cashOut ? " — الفرق رصيد للعميل في الآجل" : ""));
  };
  if (m.credit) {
    if (excess0 > 0) return askCashChoice({
      title: "فرق مستحق للعميل " + debt0.party,
      msg: "بعد المرتجع يصبح المدفوع أكبر من قيمة الفاتورة بـ " + fmt(excess0) + " ج. هل رددت له الفرق نقدا فعلا؟",
      cashLabel: "نعم، رددته نقدا — خصم " + fmt(excess0) + " ج من الخزينة",
      creditLabel: "لم أرده — يبقى رصيدا للعميل في الآجل"
    }, c => { if (c === null) return; runRet(c); });
    return runRet(false);
  }
  return askCashChoice({
    title: "تأثير المرتجع على الخزينة",
    msg: "سيُسجل خصم " + fmt(total0) + " ج من الخزينة — أي أنك سترد قيمة المرتجع للعميل نقدا فعلا.",
    cashLabel: "تأكيد — رددت " + fmt(total0) + " ج نقدا فعلا"
  }, c => { if (c === null) return; runRet(false); });
};

/* ---------- المصروفات ---------- */
$("exp-add").onclick = () => {
  const amt = parseMoney($("exp-amount").value);
  if (!amt || amt <= 0) return toast("اكتب مبلغ صحيح");
  const note = $("exp-note").value.trim() || "مصروف";
  if (!mutate(() => {
    db.moves.push({ id: uid(), ts: Date.now(), type: "expense", amount: -amt, note });
  })) return;
  $("exp-amount").value = ""; $("exp-note").value = "";
  renderAll(); toast("تم تسجيل المصروف");
};
function renderExpenses() {
  const el = $("exp-list");
  const list = db.moves.filter(m => m.type === "expense").sort((a, b) => b.ts - a.ts).slice(0, 60);
  if (!list.length) { el.innerHTML = '<div class="empty">لا توجد مصروفات</div>'; return; }
  el.innerHTML = list.map(m => `<div class="item"><div class="l1">
    <span>${esc(m.note)}</span><b class="neg">${fmt(m.amount)}</b></div>
    <div class="l2"><span>${dateStr(m.ts)}</span><button class="btn danger" data-del="${m.id}" style="padding:4px 10px;font-size:13px">حذف</button></div></div>`).join("");
  el.querySelectorAll("[data-del]").forEach(b => b.onclick = () => {
    if (!confirm("حذف المصروف وإرجاع مبلغه للخزينة؟")) return;
    if (!mutate(() => { db.moves = db.moves.filter(m => m.id !== b.dataset.del); })) return;
    renderAll(); toast("تم الحذف");
  });
}

/* ---------- التقارير ---------- */
function todayTotals() {
  const t0 = todayStart();
  const today = db.moves.filter(m => m.ts >= t0);
  const sales = today.filter(m => m.type === "sale");
  const returns = today.filter(m => m.type === "return");
  const retTotal = -returns.reduce((s, m) => s + m.amount, 0);
  const salesTotal = sales.reduce((s, m) => s + m.amount, 0) - retTotal;
  let profit = 0;
  sales.forEach(m => (m.items || []).forEach(it => { profit += Math.round((it.price - it.cost) * (it.qty - (it.ret || 0))) + (it.retProfit || 0); }));
  returns.forEach(m => (m.items || []).forEach(it => { profit -= (it.profit != null ? it.profit : Math.round((it.price - it.cost) * it.qty)); }));
  const expTotal = -today.filter(m => m.type === "expense").reduce((s, m) => s + m.amount, 0);
  /* المشتريات المدفوعة نقدا: مشتريات اليوم بأثرها النقدي + تسديدات الموردين (شراء آجل يُحسب عند الدفع الفعلي) */
  const purchTotal = -today.filter(m => m.type === "purchase" || m.type === "preturn" || (m.type === "settle" && m.kind === "purchase"))
    .reduce((s, m) => s + cashEffect(m), 0);
  const netToday = today.reduce((s, m) => s + cashEffect(m), 0);
  const creditTotal = sales.filter(m => m.credit).reduce((s, m) => s + m.amount, 0);
  return { sales, salesTotal, profit, expTotal, purchTotal, netToday, retTotal, creditTotal };
}
function stockValue(field) {
  return db.products.reduce((sum, p) => sum + Math.round((p[field] || 0) * p.stock), 0);
}
function backupLine() {
  const ts = db.meta && db.meta.lastBackup;
  if (!ts) return `<div class="rep-line"><span>آخر نسخة احتياطية</span><b class="low">لا توجد — اعمل نسخة الآن</b></div>`;
  const days = Math.floor((todayStart() - new Date(ts).setHours(0,0,0,0)) / 86400000);
  const stale = days >= 3;
  return `<div class="rep-line"><span>آخر نسخة احتياطية</span><b class="${stale ? "low" : ""}">${days <= 0 ? "اليوم" : days === 1 ? "أمس" : "منذ " + days + " يوم"}${stale ? " — يفضل نسخة جديدة" : ""}</b></div>`;
}
function renderReport() {
  const t = todayTotals();
  $("today-report").innerHTML = "<h3 style='margin-bottom:6px'>تقرير اليوم</h3>" +
    `<div class="rep-line"><span>رصيد الخزينة الآن (كل الفترات)</span><b>${fmt(balance())} ج</b></div>` +
    `<div class="rep-line"><span>مبيعات اليوم (${t.sales.length} فاتورة)</span><b class="pos">${fmt(t.salesTotal)} ج</b></div>` +
    `<div class="rep-line"><span>ربح اليوم التقديري</span><b class="pos">${fmt(t.profit)} ج</b></div>` +
    `<div class="rep-line"><span>مشتريات اليوم المدفوعة</span><b class="neg">${fmt(t.purchTotal)} ج</b></div>` +
    `<div class="rep-line"><span>مصروفات اليوم</span><b class="neg">${fmt(t.expTotal)} ج</b></div>` +
    (t.retTotal ? `<div class="rep-line"><span>مرتجعات اليوم (خصمت من المبيعات والربح)</span><b class="neg">${fmt(t.retTotal)} ج</b></div>` : "") +
    (t.creditTotal ? `<div class="rep-line"><span>منها مبيعات آجلة (لم تدخل الخزينة)</span><b>${fmt(t.creditTotal)} ج</b></div>` : "") +
    (() => { const dt = debtTotals();
      return `<div class="rep-line"><span>لنا عند العملاء (آجل)</span><b class="pos">${fmt(dt.recv)} ج</b></div>` +
             `<div class="rep-line"><span>علينا للموردين (آجل)</span><b class="neg">${fmt(dt.pay)} ج</b></div>`; })() +
    `<div class="rep-line"><span>صافي حركة اليوم (مبيعات وإيداعات ناقص مدفوعات)</span><b>${fmt(t.netToday)} ج</b></div>` +
    `<div class="rep-line"><span>قيمة المخزون بالتكلفة</span><b>${fmt(stockValue("buy"))} ج</b></div>` +
    `<div class="rep-line"><span>قيمة المخزون بسعر البيع</span><b>${fmt(stockValue("sell"))} ج</b></div>` +
    backupLine();
  const low = db.products.filter(p => !p.archived && isLow(p));
  $("share-low").style.display = low.length ? "block" : "none";
  $("low-list").innerHTML = low.length ? low.map(p =>
    `<div class="item" data-low="${p.id}"><div class="l1"><b>${esc(p.name)}</b><span class="low">${qtyFmt(p.stock)} ${unitName(p.unit)}</span></div></div>`).join("")
    : '<div class="empty">لا توجد أصناف منخفضة</div>';
  /* ضغطة على صنف ناقص تفتح إضافة مخزون مباشرة لنفس الصنف */
  $("low-list").querySelectorAll("[data-low]").forEach(el => el.onclick = () => openRestock(el.dataset.low));
  /* الأكثر مبيعا: تجميع من لقطات سطور الفواتير (تشمل الأصناف المؤرشفة)، مرتجعاتها تُخصم */
  const agg = {};
  db.moves.forEach(m => {
    const sign = m.type === "sale" ? 1 : m.type === "return" ? -1 : 0;
    if (!sign) return;
    (m.items || []).forEach(it => {
      const a = agg[it.name] = agg[it.name] || { qty: 0, total: 0, unit: (db.products.find(p => p.id === it.id) || {}).unit || "piece" };
      a.qty += sign * it.qty;
      a.total += sign * Math.round(it.price * it.qty);
    });
  });
  const top = Object.entries(agg).filter(([, a]) => a.qty > 0).sort((x, y) => y[1].total - x[1].total).slice(0, 5);
  $("top-list").innerHTML = top.length ? top.map(([name, a], i) =>
    `<div class="item"><div class="l1"><b>${i + 1}. ${esc(name)}</b><span>${fmt(a.total)} ج</span></div>
    <div class="l2"><span>الكمية المباعة: ${qtyFmt(Math.round(a.qty * 1000) / 1000)} ${unitName(a.unit)}</span></div></div>`).join("")
    : '<div class="empty">لا توجد مبيعات بعد</div>';
}
function weekTotals() {
  const t0 = todayStart() - 6 * 86400000;
  const week = db.moves.filter(m => m.ts >= t0);
  const sales = week.filter(m => m.type === "sale");
  const returns = week.filter(m => m.type === "return");
  const salesTotal = sales.reduce((s, m) => s + m.amount, 0) + returns.reduce((s, m) => s + m.amount, 0);
  let profit = 0;
  sales.forEach(m => (m.items || []).forEach(it => { profit += Math.round((it.price - it.cost) * (it.qty - (it.ret || 0))) + (it.retProfit || 0); }));
  returns.forEach(m => (m.items || []).forEach(it => { profit -= (it.profit != null ? it.profit : Math.round((it.price - it.cost) * it.qty)); }));
  const expTotal = -week.filter(m => m.type === "expense").reduce((s, m) => s + m.amount, 0);
  const purchTotal = -week.filter(m => m.type === "purchase" || m.type === "preturn" || (m.type === "settle" && m.kind === "purchase"))
    .reduce((s, m) => s + cashEffect(m), 0);
  return { sales, salesTotal, profit, expTotal, purchTotal };
}
$("rep-share-week").onclick = () => {
  const w = weekTotals();
  const text = "ابوباشا للمنظفات — ملخص آخر 7 أيام\n" +
    "المبيعات: " + fmt(w.salesTotal) + " ج (" + w.sales.length + " فاتورة)\n" +
    "الربح التقديري: " + fmt(w.profit) + " ج\n" +
    "المشتريات: " + fmt(w.purchTotal) + " ج\n" +
    "المصروفات: " + fmt(w.expTotal) + " ج\n" +
    "رصيد الخزينة: " + fmt(balance()) + " ج\n" +
    "قيمة المخزون بالتكلفة: " + fmt(stockValue("buy")) + " ج";
  if (bridge) bridge.shareText(text);
  else if (navigator.clipboard) { navigator.clipboard.writeText(text); toast("تم نسخ الملخص"); }
};
$("rep-share").onclick = () => {
  const t = todayTotals();
  const text = "ابوباشا للمنظفات — تقرير اليوم\n" +
    "المبيعات: " + fmt(t.salesTotal) + " ج (" + t.sales.length + " فاتورة)\n" +
    "المصروفات: " + fmt(t.expTotal) + " ج\n" +
    "رصيد الخزينة: " + fmt(balance()) + " ج";
  if (bridge) bridge.shareText(text);
  else if (navigator.clipboard) { navigator.clipboard.writeText(text); toast("تم نسخ التقرير"); }
};

/* ---------- تقرير فترة مخصصة ----------
   نفس حساب أرقام اليوم والأسبوع، لكن بمدى تاريخي يختاره المستخدم.
   «إلى» يشمل اليوم كاملا، والحركات تُحسب بأثرها النقدي الفعلي مثل باقي التقارير */
function ymdToTs(s) {
  const p = String(s || "").split("-");
  if (p.length !== 3) return null;
  const t = new Date(+p[0], +p[1] - 1, +p[2]).getTime();
  return isNaN(t) ? null : t;
}
function tsToYmd(ts) {
  const d = new Date(ts);
  return d.getFullYear() + "-" + String(d.getMonth() + 1).padStart(2, "0") + "-" + String(d.getDate()).padStart(2, "0");
}
function periodRange() {
  const f = ymdToTs($("per-from").value), t = ymdToTs($("per-to").value);
  if (f == null || t == null) return null;
  if (f <= t) return { t0: f, t1: t + 86400000 };
  return { t0: t, t1: f + 86400000 };
}
function periodTotals(t0, t1) {
  const rows = db.moves.filter(m => m.ts >= t0 && m.ts < t1);
  const sales = rows.filter(m => m.type === "sale");
  const returns = rows.filter(m => m.type === "return");
  const salesTotal = sales.reduce((s, m) => s + m.amount, 0) + returns.reduce((s, m) => s + m.amount, 0);
  let profit = 0;
  sales.forEach(m => (m.items || []).forEach(it => { profit += Math.round((it.price - it.cost) * (it.qty - (it.ret || 0))) + (it.retProfit || 0); }));
  returns.forEach(m => (m.items || []).forEach(it => { profit -= (it.profit != null ? it.profit : Math.round((it.price - it.cost) * it.qty)); }));
  const expTotal = -rows.filter(m => m.type === "expense").reduce((s, m) => s + m.amount, 0);
  const purchTotal = -rows.filter(m => m.type === "purchase" || m.type === "preturn" || (m.type === "settle" && m.kind === "purchase"))
    .reduce((s, m) => s + cashEffect(m), 0);
  const net = rows.reduce((s, m) => s + cashEffect(m), 0);
  return { sales, salesTotal, profit, expTotal, purchTotal, net };
}
function renderPeriod() {
  const r = periodRange();
  const el = $("per-report");
  if (!el) return null;
  if (!r) { el.innerHTML = '<div class="empty">اختار تاريخ البداية والنهاية</div>'; return null; }
  const t = periodTotals(r.t0, r.t1);
  el.innerHTML =
    `<div class="rep-line"><span>مبيعات الفترة (${t.sales.length} فاتورة)</span><b class="pos">${fmt(t.salesTotal)} ج</b></div>` +
    `<div class="rep-line"><span>ربح الفترة التقديري</span><b class="pos">${fmt(t.profit)} ج</b></div>` +
    `<div class="rep-line"><span>مشتريات مدفوعة</span><b class="neg">${fmt(t.purchTotal)} ج</b></div>` +
    `<div class="rep-line"><span>مصروفات</span><b class="neg">${fmt(t.expTotal)} ج</b></div>` +
    `<div class="rep-line"><span>صافي الحركة النقدية</span><b>${fmt(t.net)} ج</b></div>`;
  return { r, t };
}
$("per-from").onchange = renderPeriod;
$("per-to").onchange = renderPeriod;
$("per-share").onclick = () => {
  const p = renderPeriod();
  if (!p) return toast("اختار تاريخ البداية والنهاية");
  const { r, t } = p;
  const text = "ابوباشا للمنظفات — تقرير الفترة\n" +
    "من " + tsToYmd(r.t0) + " إلى " + tsToYmd(r.t1 - 86400000) + "\n" +
    "المبيعات: " + fmt(t.salesTotal) + " ج (" + t.sales.length + " فاتورة)\n" +
    "الربح التقديري: " + fmt(t.profit) + " ج\n" +
    "المشتريات المدفوعة: " + fmt(t.purchTotal) + " ج\n" +
    "المصروفات: " + fmt(t.expTotal) + " ج\n" +
    "صافي الحركة النقدية: " + fmt(t.net) + " ج\n" +
    "رصيد الخزينة الآن: " + fmt(balance()) + " ج";
  if (bridge) bridge.shareText(text);
  else if (navigator.clipboard) { navigator.clipboard.writeText(text); toast("تم نسخ التقرير"); }
};
/* البداية الافتراضية: آخر 7 أيام حتى اليوم */
(function initPeriod() {
  const t0 = todayStart();
  $("per-from").value = tsToYmd(t0 - 6 * 86400000);
  $("per-to").value = tsToYmd(t0);
  renderPeriod();
})();

/* ---------- النسخ الاحتياطي ---------- */
$("backup-export").onclick = () => {
  const d = new Date();
  const name = "abobasha-backup-" + d.getFullYear() +
    String(d.getMonth() + 1).padStart(2, "0") + String(d.getDate()).padStart(2, "0") + "-" +
    String(d.getHours()).padStart(2, "0") + String(d.getMinutes()).padStart(2, "0") + ".json";
  const json = JSON.stringify(db);
  if (bridge) {
    /* الطابع الزمني يُسجل فقط عند تأكيد الكتابة الأصلية عبر onBackupExported */
    bridge.exportBackup(name, json);
  } else {
    const a = document.createElement("a");
    a.href = URL.createObjectURL(new Blob([json], { type: "application/json" }));
    a.download = name; a.click();
    markBackupDone();
  }
};
window.onBackupExported = ok => {
  if (ok) markBackupDone();
  else toast("فشل إنشاء النسخة الاحتياطية — حاول مرة أخرى");
};
function markBackupDone() {
  mutate(() => { db.meta = db.meta || {}; db.meta.lastBackup = Date.now(); });
  renderReport();
  toast("تم إنشاء النسخة");
}
$("backup-import").onclick = () => {
  if (!confirm("استرجاع نسخة يستبدل كل البيانات الحالية. متابعة؟")) return;
  if (bridge) bridge.importBackup();
  else toast("الاسترجاع متاح داخل التطبيق فقط");
};
window.onBackupImportedBase64 = b64 => {
  try {
    const text = new TextDecoder("utf-8").decode(Uint8Array.from(atob(b64), c => c.charCodeAt(0)));
    const d = JSON.parse(text);
    if (!d || !Array.isArray(d.products) || !Array.isArray(d.moves)) throw new Error("bad");
    if (!Array.isArray(d.debts)) d.debts = [];
    cart = [];
    if (!mutate(() => { db = d; })) return;
    renderAll(); toast("تم استرجاع النسخة");
  } catch (e) { toast("الملف غير صالح"); }
};

/* ---------- المشتريات: فاتورة شراء مستقلة ----------
   سطر = صنف + كمية + سعر شراء الوحدة. نقدي: حركة purchase بأثر نقدي كامل.
   آجل: دَين للمورد، والأثر النقدي = الدفعة المقدمة فقط ثم التسديدات من شاشة الآجل.
   المخزون وسعر الشراء يتحدثان مرة واحدة فقط لكل سطر — لا ازدواج */
let pcart = [];
function renderPurchSearch() {
  const q = $("purch-search").value.trim();
  const el = $("purch-results");
  if (!q) { el.innerHTML = ""; return; }
  const list = db.products.filter(p => !p.archived && (p.name.includes(q) || (p.barcode && p.barcode.includes(q)))).slice(0, 8);
  el.innerHTML = list.map(p => `<div class="item" data-id="${p.id}">
    <div class="l1"><b>${esc(p.name)}</b><span>آخر شراء: ${fmt(p.buy)} ج</span></div>
    <div class="l2"><span>المتاح: ${qtyFmt(p.stock)} ${unitName(p.unit)}</span></div></div>`).join("")
    || '<div class="empty">لا يوجد صنف بهذا الاسم — أضفه من شاشة الأصناف أولا</div>';
  el.querySelectorAll(".item").forEach(it => it.onclick = () => {
    const p = db.products.find(x => x.id === it.dataset.id);
    const ex = pcart.find(l => l.id === p.id);
    if (ex) ex.qty += 1; else pcart.push({ id: p.id, qty: 1, cost: p.buy || 0 });
    $("purch-search").value = ""; renderPurchSearch(); renderPcart();
  });
}
$("purch-search").oninput = renderPurchSearch;
function renderPcart() {
  const el = $("pcart");
  if (!pcart.length) { el.innerHTML = '<div class="empty">فاتورة الشراء فارغة</div>'; $("pcart-total").textContent = "0"; return; }
  el.innerHTML = pcart.map((l, i) => {
    const p = db.products.find(x => x.id === l.id);
    if (!p) return "";
    return `<div class="item"><div class="l1"><b>${esc(p.name)}</b><span>${fmt(Math.round(l.qty * l.cost))} ج</span></div>
    <div class="l2"><div class="qty-ctl">
      <button data-pa="dec" data-i="${i}">−</button>
      <input type="text" inputmode="decimal" value="${qtyFmt(l.qty)}" data-pi="${i}">
      <button data-pa="inc" data-i="${i}">+</button>
    </div><span><input class="price-edit" type="text" inputmode="decimal" value="${fmt(l.cost)}" data-pc="${i}" title="سعر شراء الوحدة"> ج / ${unitName(p.unit)}</span></div></div>`;
  }).join("");
  $("pcart-total").textContent = fmt(pcart.reduce((sum, l) => sum + Math.round(l.qty * l.cost), 0));
  el.querySelectorAll("button[data-pa]").forEach(b => b.onclick = () => {
    const l = pcart[+b.dataset.i];
    const p = db.products.find(x => x.id === l.id);
    l.qty = Math.round((l.qty + (b.dataset.pa === "inc" ? 1 : -1)) * 1000) / 1000;
    if (l.qty <= 0) pcart.splice(+b.dataset.i, 1);
    renderPcart();
  });
  el.querySelectorAll("input[data-pi]").forEach(inp => inp.onchange = () => {
    const i = +inp.dataset.pi;
    const p = db.products.find(x => x.id === pcart[i].id);
    const v = parseQty(inp.value, p ? p.unit : "piece");
    if (!v) pcart.splice(i, 1); else pcart[i].qty = v;
    renderPcart();
  });
  el.querySelectorAll("input[data-pc]").forEach(inp => inp.onchange = () => {
    const v = parseMoney(inp.value);
    if (v === null || v < 0) { renderPcart(); return; }
    pcart[+inp.dataset.pc].cost = v;
    renderPcart();
  });
}
$("purch-paymode").onchange = () => {
  $("purch-upfront").style.display = $("purch-paymode").value === "credit" ? "" : "none";
};
let buyingNow = false;
$("purch-confirm").onclick = () => {
  if (buyingNow) return;
  if (!pcart.length) return toast("فاتورة الشراء فارغة");
  for (const l of pcart) {
    if (!db.products.find(x => x.id === l.id)) return toast("صنف في الفاتورة لم يعد موجودا");
    if (!l.qty || l.qty <= 0) return toast("راجع الكميات");
    if (l.cost == null || l.cost <= 0) return toast("راجع سعر شراء كل سطر");
  }
  const creditOn = $("purch-paymode").value === "credit";
  const party = ($("purch-party").value || "").trim().replace(/\s+/g, " ");
  if (creditOn && !party) return toast("اكتب اسم المورد للشراء الآجل");
  const total = Math.round(pcart.reduce((sum, l) => sum + l.qty * l.cost, 0));
  let upfront = 0;
  if (creditOn && $("purch-upfront").value.trim() !== "") {
    upfront = parseMoney($("purch-upfront").value);
    if (upfront === null || upfront < 0) return toast("راجع الدفعة المقدمة");
    if (upfront > total) return toast("الدفعة المقدمة أكبر من إجمالي الفاتورة");
  }
  buyingNow = true;
  try {
    if (!mutate(() => {
      const items = pcart.map(l => {
        const p = db.products.find(x => x.id === l.id);
        p.stock = Math.round((p.stock + l.qty) * 1000) / 1000;
        p.buy = l.cost;
        return { id: l.id, name: p.name, qty: l.qty, price: l.cost, cost: l.cost, left: p.stock };
      });
      const mv = { id: uid(), ts: Date.now(), type: "purchase", amount: -total,
        note: "فاتورة شراء " + items.length + " صنف" + (party ? " — " + party : ""), items };
      if (creditOn) {
        const debt = { id: uid(), ts: Date.now(), kind: "purchase", party, kept: total, paid: upfront, refId: mv.id };
        db.debts.push(debt);
        mv.cashAmount = -upfront;
        mv.credit = { debtId: debt.id, party };
      }
      db.moves.push(mv);
      pcart = [];
    })) return;
    $("purch-party").value = ""; $("purch-upfront").value = "";
    renderAll();
    toast(creditOn ? "تم تسجيل الشراء آجل: " + fmt(total) + " ج لـ " + party + (upfront ? " (دفع " + fmt(upfront) + " ج مقدما)" : "")
                   : "تم تسجيل الشراء: " + fmt(total) + " ج");
  } finally { buyingNow = false; }
};
function renderPurchList() {
  const el = $("purch-list");
  const list = db.moves.filter(m => m.type === "purchase").sort((a, b) => b.ts - a.ts).slice(0, 30);
  if (!list.length) { el.innerHTML = '<div class="empty">لا توجد فواتير شراء بعد</div>'; return; }
  el.innerHTML = list.map(m => {
    const items = (m.items || []).map(it =>
      `<div class="l2"><span>${esc(it.name)} ×${qtyFmt(it.qty)}</span><span>${fmt(Math.round(it.qty * it.price))} ج</span></div>`).join("");
    const creditInfo = m.credit ? (() => {
      const d = db.debts.find(x => x.id === m.credit.debtId);
      const left = d ? Math.max(0, d.kept - d.paid) : 0;
      return `<div class="l2"><span>آجل: ${left > 0 ? "المتبقي <b class=\"neg\">" + fmt(left) + " ج</b>" : "<b class=\"pos\">سُدد بالكامل</b>"}</span></div>`;
    })() : "";
    return `<div class="item"><div class="l1"><span>${esc(m.note)}</span><b class="neg">${fmt(-m.amount)} ج</b></div>
    ${items}${creditInfo}<div class="l2"><span>${dateStr(m.ts)}${m.returnedFull ? " — تم إرجاعها بالكامل" : ""}</span><span><button class="btn" data-pedit="${m.id}" style="padding:4px 10px;font-size:13px">تعديل</button> ${preturnableQty(m) > 0 ? `<button class="btn danger" data-pret="${m.id}" style="padding:4px 10px;font-size:13px">مرتجع</button>` : ""}</span></div></div>`;
  }).join("");
  el.querySelectorAll("[data-pedit]").forEach(b => b.onclick = () => openEditPurch(b.dataset.pedit));
  el.querySelectorAll("[data-pret]").forEach(b => b.onclick = () => openPReturn(b.dataset.pret));
}

/* ---------- تعديل/مرتجع فاتورة شراء ----------
   مرآة قواعد البيع باتجاه المورد: الإرجاع يخصم من المخزون (بشرط توفره فعليا)،
   ونقد المرتجع لا يتجاوز ما دُفع للمورد فعلا؛ تعديل فاتورة آجلة يسوّي دين المورد
   ويرد له أي زيادة مدفوعة. كل التغييرات ذرية عبر mutate */
function preturnableQty(m) {
  if (m.type !== "purchase") return 0;
  return (m.items || []).reduce((sum, it) => sum + Math.max(0, it.qty - (it.ret || 0)), 0);
}
let editPurchId = null;
function openEditPurch(id) {
  const m = db.moves.find(x => x.id === id);
  if (!m || m.type !== "purchase") return;
  if ((m.items || []).length && (m.items || []).every(it => (it.ret || 0) >= it.qty))
    return toast("الفاتورة مرتجعة بالكامل — لا يمكن تعديلها");
  editPurchId = id;
  $("ep-title").textContent = "تعديل فاتورة شراء " + fmt(-m.amount) + " ج — " + dateStr(m.ts);
  $("ep-lines").innerHTML = (m.items || []).map((it, i) => {
    const p = db.products.find(x => x.id === it.id);
    return `<div class="es-line" data-pline="${i}">
      <div class="l2"><b>${esc(it.name)}</b><button class="btn danger" data-epdel="${i}" style="padding:4px 10px;font-size:13px">حذف السطر</button></div>
      <div class="l2"><span>الكمية${p ? " (المتاح الآن " + qtyFmt(p.stock) + " " + unitName(p.unit) + ")" : ""}${it.ret ? " — مُرجع منها " + qtyFmt(it.ret) : ""}</span>
        <input type="text" inputmode="decimal" data-epq="${i}" value="${qtyFmt(it.qty)}" style="width:80px"></div>
      <div class="l2"><span>سعر الشراء في الفاتورة</span>
        <input type="text" inputmode="decimal" data-epp="${i}" value="${fmt(it.price)}" style="width:80px"></div>
    </div>`;
  }).join("");
  document.querySelectorAll("[data-epdel]").forEach(b => b.onclick = () => {
    const line = document.querySelector('[data-pline="' + b.dataset.epdel + '"]');
    if (line) line.style.display = "none";
    b.dataset.deleted = "1";
  });
  openModal("modal-epurch");
}
$("ep-save").onclick = () => {
  const m = db.moves.find(x => x.id === editPurchId);
  if (!m) { closeModals(); return; }
  const edits = [];
  const removed = [];
  let bad = null;
  (m.items || []).forEach((it, i) => {
    const delBtn = document.querySelector('[data-epdel="' + i + '"]');
    const p = db.products.find(x => x.id === it.id);
    if (delBtn && delBtn.dataset.deleted) {
      if (!p) { bad = "الصنف \"" + it.name + "\" غير موجود في الأصناف — أعد إضافته (أو استرجعه من الأرشيف) ثم عدّل الفاتورة"; return; }
      removed.push({ it, p });
      return;
    }
    const q = parseQty(document.querySelector('[data-epq="' + i + '"]').value, p ? p.unit : "piece");
    const price = parseMoney(document.querySelector('[data-epp="' + i + '"]').value);
    if (!q) { bad = "راجع كمية سطر " + it.name; return; }
    if (price === null || price < 0) { bad = "راجع سعر سطر " + it.name; return; }
    if (it.ret && q < it.ret) { bad = it.name + ": لا يمكن تقليل الكمية عن المُرجع (" + qtyFmt(it.ret) + ")"; return; }
    if (!p) { bad = "الصنف \"" + it.name + "\" غير موجود في الأصناف — أعد إضافته (أو استرجعه من الأرشيف) ثم عدّل الفاتورة"; return; }
    edits.push({ it, p, q, price });
  });
  if (bad) return toast(bad);
  if (!edits.length) return toast("لا يمكن تفريغ الفاتورة — استخدم المرتجع بدل حذف كل السطور");
  /* التعديل/الحذف يخصم بضاعة من المخزون؛ ننبه قبل أن يصبح الرصيد بالسالب */
  /* الشراء زاد المخزون — التصحيح يعكس بالاتجاه المعاكس للبيع */
  const over = edits.find(({ p, q, it }) => p.stock - it.qty + q < 0)
    || removed.map(({ it, p }) => ({ it, p })).find(({ it, p }) => p.stock - (it.qty - (it.ret || 0)) < 0);
  if (over && !confirm(over.it.name + ": المتاح بعد التسوية سيصبح بالسالب. متابعة؟")) return;
  const debt0 = m.credit ? db.debts.find(d => d.id === m.credit.debtId) : null;
  const keptNew = edits.reduce((sum, { it, q, price }) => sum + Math.round(price * (q - (it.ret || 0))), 0);
  const excess0 = debt0 ? debt0.paid - keptNew : 0;
  const runEdit = cashIn => {
  if (!mutate(() => {
    let total = 0;
    const items = edits.map(({ it, p, q, price }) => {
      p.stock = Math.round((p.stock - it.qty + q) * 1000) / 1000;
      const ret = it.ret || 0;
      total += Math.round(price * (q - ret)) + (it.retAmt || 0);
      return Object.assign({}, it, { qty: q, price, cost: price, left: p.stock,
        retBasisAmt: Math.round(price * (q - ret)), retAmtPost: 0 });
    });
    removed.forEach(({ it, p }) => {
      const back = Math.round((it.qty - (it.ret || 0)) * 1000) / 1000;
      if (back > 0) p.stock = Math.round((p.stock - back) * 1000) / 1000;
      total += it.retAmt || 0;
    });
    m.items = items;
    m.amount = -total;
    if (m.credit) {
      const debt = db.debts.find(d => d.id === m.credit.debtId);
      if (debt) {
        debt.kept = keptNew;
        /* الفرق المستحق من المورد لا يدخل الخزينة إلا باختيار صريح؛ وإلا يبقى رصيدا لنا عنده */
        if (excess0 > 0 && cashIn) {
          debt.paid = debt.kept;
          db.moves.push({ id: uid(), ts: Date.now(), type: "in", amount: excess0,
            note: "رد فرق من المورد " + debt.party + " بعد تعديل فاتورة شراء آجل" });
        }
      }
    }
    if (!/\(معدلة\)$/.test(m.note || "")) m.note = (m.note || "فاتورة شراء") + " (معدلة)";
  })) return;
    closeModals(); renderAll();
    toast("تم تعديل فاتورة الشراء وتسوية المخزون والخزينة" + (excess0 > 0 && !cashIn ? " — الفرق رصيد لك في الآجل" : ""));
  };
  if (m.credit) {
    if (excess0 > 0) return askCashChoice({
      title: "فرق مستحق لك من المورد " + debt0.party,
      msg: "بعد التعديل يصبح المدفوع للمورد أكبر من قيمة الفاتورة بـ " + fmt(excess0) + " ج. هل استلمت منه الفرق نقدا فعلا؟",
      cashLabel: "نعم، استلمته نقدا — إيداع " + fmt(excess0) + " ج في الخزينة",
      creditLabel: "لم أستلمه — يبقى رصيدا لي عند المورد في الآجل"
    }, c => { if (c === null) return; runEdit(c); });
    return runEdit(false);
  }
  /* شراء نقدي: تغيير الإجمالي = تحريك نقد مسجل بالاتجاه الصحيح قبل الحفظ، أو إلغاء العملية */
  const totalNew0 = edits.reduce((sum, { it, q, price }) => sum + Math.round(price * (q - (it.ret || 0))) + (it.retAmt || 0), 0)
    + removed.reduce((sum, { it }) => sum + (it.retAmt || 0), 0);
  const cashDelta = totalNew0 - (-m.amount); /* سالب: زيادة تعني مالا راجعا من المورد */
  if (cashDelta !== 0) return askCashChoice({
    title: "تأثير التعديل على الخزينة",
    msg: cashDelta < 0
      ? "التعديل قلّل إجمالي فاتورة الشراء. سيُسجل دخول " + fmt(-cashDelta) + " ج في الخزينة — أي أن المورد رد لك الفرق نقدا فعلا."
      : "التعديل زاد إجمالي فاتورة الشراء. سيُسجل خصم " + fmt(cashDelta) + " ج من الخزينة — أي أنك دفعت فرقا إضافيا للمورد نقدا فعلا.",
    cashLabel: "تأكيد — النقد تحرك فعلا بهذا المبلغ"
  }, c => { if (c === null) return; runEdit(false); });
  runEdit(false);
};

/* فرق مستحق لطرف (رد لعميل أو قبض من مورد) لا يتحرك في الخزينة استنادا للسجلات وحدها:
   يُعرض اختيار صريح مسمى — نقد سُلّم/استُلم فعلا الآن، أو يبقى رصيدا في الآجل.
   "تراجع" يلغي العملية كلها قبل أي تغيير. لا OK/Cancel مبهم */
let ccCb = null;
function askCashChoice(o, cb) {
  ccCb = cb;
  $("cc-title").textContent = o.title;
  $("cc-msg").textContent = o.msg;
  $("cc-cash").textContent = o.cashLabel;
  $("cc-credit").style.display = o.creditLabel ? "" : "none";
  if (o.creditLabel) $("cc-credit").textContent = o.creditLabel;
  openModal("modal-cashchoice");
}
$("cc-cash").onclick = () => { const cb = ccCb; ccCb = null; closeModals(); if (cb) cb(true); };
$("cc-credit").onclick = () => { const cb = ccCb; ccCb = null; closeModals(); if (cb) cb(false); };
$("cc-abort").onclick = () => { const cb = ccCb; ccCb = null; closeModals(); if (cb) cb(null); };
let preturnId = null;
function openPReturn(id) {
  const m = db.moves.find(x => x.id === id);
  if (!m || m.type !== "purchase" || preturnableQty(m) <= 0) return;
  preturnId = id;
  $("pret-title").textContent = "مرتجع شراء فاتورة " + fmt(-m.amount) + " ج — " + dateStr(m.ts);
  $("pret-lines").innerHTML = (m.items || []).map((it, i) => {
    const avail = Math.max(0, it.qty - (it.ret || 0));
    const p = db.products.find(x => x.id === it.id);
    return `<div class="es-line"><div class="l2"><b>${esc(it.name)}</b><span>${fmt(it.price)} ج</span></div>
      <div class="l2"><span>المتاح للإرجاع: ${qtyFmt(avail)}${p ? " — في المخزون الآن: " + qtyFmt(p.stock) : ""}</span>
      <input type="text" inputmode="decimal" value="" placeholder="0" data-prl="${i}" style="width:80px"></div></div>`;
  }).join("");
  openModal("modal-preturn");
}
$("pret-save").onclick = () => {
  const m = db.moves.find(x => x.id === preturnId);
  if (!m) { closeModals(); return; }
  const picks = [];
  let bad = false;
  document.querySelectorAll("[data-prl]").forEach(inp => {
    const it = m.items[+inp.dataset.prl];
    const avail = Math.max(0, it.qty - (it.ret || 0));
    const unit = (db.products.find(x => x.id === it.id) || {}).unit || "piece";
    let q = inp.value.trim() === "" ? 0 : parseFloat(normDigits(inp.value));
    if (isNaN(q)) { bad = true; return; }
    q = unit === "piece" ? Math.round(q) : Math.round(q * 1000) / 1000;
    if (q < 0 || q > avail) bad = true;
    else if (q > 0) {
      const p = db.products.find(x => x.id === it.id);
      picks.push({ it, p, q });
    }
  });
  if (bad) return toast("كمية مرتجع أكبر من المتاح في الفاتورة");
  if (!picks.length) { closeModals(); return; }
  for (const { it, p, q } of picks) {
    if (!p) {
      closeModals();
      return toast("الصنف \"" + it.name + "\" غير موجود في الأصناف — أعد إضافته (أو استرجعه من الأرشيف) ثم سجل المرتجع");
    }
    /* لا يمكن إرجاع للمورد بضاعة لم تعد في المخزون فعليا */
    if (p.stock < q) return toast(it.name + ": المخزون الحالي (" + qtyFmt(p.stock) + ") أقل من كمية المرتجع");
  }
  const pretCalc = (it, q) => {
    const newRet = Math.round(((it.ret || 0) + q) * 1000) / 1000;
    const isFinal = newRet === it.qty;
    /* نفس قاعدة تقريب مرتجع البيع: آخر جزء من السطر يغلق على إجمالي السطر قرشا بقرش */
    const hasBasis = it.retBasisAmt != null;
    const lineRefund = isFinal
      ? (hasBasis ? it.retBasisAmt - (it.retAmtPost || 0) : Math.round(it.price * it.qty) - (it.retAmt || 0))
      : Math.round(it.price * q);
    return { newRet, hasBasis, lineRefund };
  };
  const total0 = picks.reduce((sum, { it, q }) => sum + pretCalc(it, q).lineRefund, 0);
  const debt0 = m.credit ? db.debts.find(d => d.id === m.credit.debtId) : null;
  const keptNew = debt0 ? Math.max(0, debt0.kept - total0) : 0;
  const excess0 = debt0 ? debt0.paid - keptNew : 0;
  const runRet = cashIn => {
  if (!mutate(() => {
    let total = 0;
    const items = picks.map(({ it, p, q }) => {
      const { newRet, hasBasis, lineRefund } = pretCalc(it, q);
      it.ret = newRet;
      it.retAmt = (it.retAmt || 0) + lineRefund;
      if (hasBasis) it.retAmtPost = (it.retAmtPost || 0) + lineRefund;
      total += lineRefund;
      p.stock = Math.round((p.stock - q) * 1000) / 1000;
      return { id: it.id, name: it.name, qty: q, price: it.price, cost: it.cost, left: p.stock };
    });
    m.returnedFull = preturnableQty(m) <= 0;
    const rmv = { id: uid(), ts: Date.now(), type: "preturn", amount: total,
      note: "مرتجع شراء فاتورة " + dateStr(m.ts), items, refId: m.id };
    if (m.credit) {
      /* آجل: يخصم من دين المورد، ولا يدخل الخزينة فرق إلا باختيار صريح — وإلا رصيد لنا */
      const debt = db.debts.find(d => d.id === m.credit.debtId);
      if (debt) {
        debt.kept = keptNew;
        rmv.cashAmount = excess0 > 0 && cashIn ? excess0 : 0;
        if (rmv.cashAmount > 0) debt.paid = debt.kept;
      } else rmv.cashAmount = 0;
    } else {
      rmv.cashAmount = total;
    }
    db.moves.push(rmv);
  })) return;
    closeModals(); renderAll();
    toast("تم تسجيل مرتجع الشراء وخصم الكميات من المخزون" + (excess0 > 0 && !cashIn ? " — الفرق رصيد لك في الآجل" : ""));
  };
  if (m.credit) {
    if (excess0 > 0) return askCashChoice({
      title: "فرق مستحق لك من المورد " + debt0.party,
      msg: "بعد المرتجع يصبح المدفوع للمورد أكبر من قيمة الفاتورة بـ " + fmt(excess0) + " ج. هل استلمت منه الفرق نقدا فعلا؟",
      cashLabel: "نعم، استلمته نقدا — إيداع " + fmt(excess0) + " ج في الخزينة",
      creditLabel: "لم أستلمه — يبقى رصيدا لي عند المورد في الآجل"
    }, c => { if (c === null) return; runRet(c); });
    return runRet(false);
  }
  return askCashChoice({
    title: "تأثير مرتجع الشراء على الخزينة",
    msg: "سيُسجل دخول " + fmt(total0) + " ج في الخزينة — أي أن المورد رد لك قيمة المرتجع نقدا فعلا.",
    cashLabel: "تأكيد — استلمت " + fmt(total0) + " ج نقدا فعلا"
  }, c => { if (c === null) return; runRet(false); });
};


/* ---------- الآجل: ديون العملاء والموردين ----------
   debt = { kind: sale (لنا على عميل) | purchase (علينا لمورد), party, kept, paid, refId }
   kept = القيمة الحالية المستحقة (تتحدث مع تعديل الفاتورة والمرتجعات)، paid = ما سُدد فعلا.
   الخزينة لا تتحرك إلا بحركة settle عند قبض/دفع فعلي، بحد أقصى المتبقي */
function debtOutstanding(d) { return Math.max(0, d.kept - d.paid); }
/* خام بلا قص: السالب يعني دفعنا للمورد أكثر من قيمته الحالية = رصيد لنا عنده */
function debtOutstandingRaw(d) { return d.kept - d.paid; }
function debtTotals() {
  let recv = 0, pay = 0;
  db.debts.forEach(d => { const o = debtOutstanding(d); if (d.kind === "sale") recv += o; else pay += o; });
  return { recv, pay };
}
function partyGroups() {
  const g = {};
  db.debts.forEach(d => {
    const k = d.kind + "|" + d.party;
    (g[k] = g[k] || { kind: d.kind, party: d.party, debts: [], out: 0 }).debts.push(d);
    g[k].out += debtOutstandingRaw(d);
  });
  return Object.values(g).sort((a, b) => b.out - a.out);
}
function debtQ() { const el = $("debt-search"); return el ? el.value.trim() : ""; }
$("debt-search").oninput = renderDebts;
function renderDebts() {
  const t = debtTotals();
  $("debt-recv").textContent = fmt(t.recv) + " ج";
  $("debt-pay").textContent = fmt(t.pay) + " ج";
  const gs = partyGroups().filter(g => !debtQ() || g.party.includes(debtQ()));
  $("debt-list").innerHTML = gs.length ? gs.map((g, i) =>
    `<div class="item" data-pty="${i}"><div class="l1"><b>${esc(g.party)}</b>
    <span class="${g.out > 0 ? (g.kind === "sale" ? "pos" : "neg") : ""}">${g.out > 0 ? fmt(g.out) + " ج" : g.out < 0 ? (g.kind === "sale" ? "رصيد له: " : "رصيد لك: ") + fmt(-g.out) + " ج" : "سُدد بالكامل"}</span></div>
    <div class="l2"><span>${g.kind === "sale" ? "عميل — لنا عليه" : "مورد — له علينا"} · ${g.debts.length} عملية</span></div></div>`).join("")
    : (debtQ() ? '<div class="empty">لا يوجد عميل أو مورد بهذا الاسم</div>' : '<div class="empty">لا توجد ديون آجلة — البيع أو الشراء الآجل يظهر هنا</div>');
  $("debt-list").querySelectorAll("[data-pty]").forEach(el => el.onclick = () => openParty(gs[+el.dataset.pty]));
  /* اقتراحات أسماء الأطراف في البيع والشراء */
  $("party-list").innerHTML = [...new Set(db.debts.map(d => d.party))].map(p => `<option value="${esc(p)}">`).join("");
}
let partyCtx = null;
function openParty(g) {
  partyCtx = g;
  $("pty-title").textContent = g.party + (g.kind === "sale" ? " — عميل" : " — مورد");
  $("pty-debts").innerHTML = g.debts.slice().sort((a, b) => b.ts - a.ts).map(d => {
    const o = debtOutstandingRaw(d);
    return `<div class="item"><div class="l1"><span>${dateStr(d.ts)}</span><b>${fmt(d.kept)} ج</b></div>
    <div class="l2"><span>سُدد: ${fmt(d.paid)} ج</span><span>${o > 0 ? "المتبقي: <b class=\"neg\">" + fmt(o) + " ج</b>" : o < 0 ? "<b class=\"pos\">" + (g.kind === "sale" ? "رصيد له: " : "رصيد لك: ") + fmt(-o) + " ج</b>" : "<b class=\"pos\">سُدد بالكامل</b>"}</span></div></div>`;
  }).join("");
  $("pty-amount").value = "";
  $("pty-save").textContent = g.out < 0
    ? (g.kind === "sale" ? "رد الرصيد نقدا للعميل" : "استلام الرصيد نقدا من المورد")
    : (g.kind === "sale" ? "تسجيل قبض" : "تسجيل دفع");
  openModal("modal-party");
}
$("pty-save").onclick = () => {
  if (!partyCtx) return;
  const amt = parseMoney($("pty-amount").value);
  if (!amt || amt <= 0) return toast("اكتب مبلغ صحيح");
  const out = partyGroups().find(g => g.kind === partyCtx.kind && g.party === partyCtx.party);
  const outstanding = out ? out.out : 0;
  if (outstanding === 0) return toast("لا يوجد متبقي على " + partyCtx.party);
  const g = partyCtx;
  if (outstanding < 0) {
    /* تسوية رصيد قائم نقدا: عميل له رصيد ⇒ نرده (خصم)، مورد لنا عنده رصيد ⇒ نستلمه (إيداع).
       يُقصّ من أقدم الديون ذات الدفع الزائد أولا، وبحد أقصى الرصيد نفسه */
    const credit = -outstanding;
    if (amt > credit) return toast("المبلغ أكبر من الرصيد (" + fmt(credit) + " ج)");
    if (!mutate(() => {
      let left = amt;
      db.debts.filter(d => d.kind === g.kind && d.party === g.party && d.paid > d.kept)
        .sort((a, b) => a.ts - b.ts).forEach(d => {
          const over = d.paid - d.kept;
          const cut = Math.min(over, left);
          if (cut > 0) { d.paid -= cut; left -= cut; }
        });
      db.moves.push({ id: uid(), ts: Date.now(), type: "settle",
        amount: g.kind === "sale" ? -amt : amt, kind: g.kind,
        note: (g.kind === "sale" ? "رد رصيد نقدا للعميل " : "استلام رصيد نقدا من المورد ") + g.party });
    })) return;
    closeModals(); renderAll(); toast("تم تسوية الرصيد نقدا: " + fmt(amt) + " ج");
    return;
  }
  if (amt > outstanding) return toast("الدفعة أكبر من المتبقي (" + fmt(outstanding) + " ج)");
  if (!mutate(() => {
    /* التوزيع على أقدم الديون أولا */
    let left = amt;
    db.debts.filter(d => d.kind === g.kind && d.party === g.party).sort((a, b) => a.ts - b.ts).forEach(d => {
      const o = debtOutstanding(d);
      const pay = Math.min(o, left);
      if (pay > 0) { d.paid += pay; left -= pay; }
    });
    db.moves.push({ id: uid(), ts: Date.now(), type: "settle",
      amount: g.kind === "sale" ? amt : -amt, kind: g.kind,
      note: (g.kind === "sale" ? "تسديد من العميل " : "تسديد للمورد ") + g.party });
  })) return;
  closeModals(); renderAll(); toast("تم التسجيل: " + fmt(amt) + " ج");
};
/* كشف حساب الطرف كنص — بضغطة المستخدم فقط عبر ورقة مشاركة النظام */
$("pty-share").onclick = () => {
  if (!partyCtx) return;
  const g = partyCtx;
  const rows = g.debts.slice().sort((a, b) => a.ts - b.ts).map(d => {
    const o = debtOutstandingRaw(d);
    return tsToYmd(d.ts) + " — " + fmt(d.kept) + " ج" + (d.paid ? " (سُدد " + fmt(d.paid) + " ج)" : "") +
      (o > 0 ? " — متبقي " + fmt(o) + " ج" : "");
  });
  const tail = g.out > 0
    ? (g.kind === "sale" ? "المطلوب: " : "المطلوب دفعه: ") + fmt(g.out) + " ج"
    : g.out < 0
      ? (g.kind === "sale" ? "رصيد دائن للعميل: " : "رصيد لنا عند المورد: ") + fmt(-g.out) + " ج"
      : "الحساب مسدد بالكامل";
  const text = "ابوباشا للمنظفات — كشف حساب\n" + g.party + (g.kind === "sale" ? " (عميل)" : " (مورد)") + "\n" +
    rows.join("\n") + "\n" + tail;
  if (bridge) bridge.shareText(text);
  else if (navigator.clipboard) { navigator.clipboard.writeText(text); toast("تم نسخ كشف الحساب"); }
};

/* ---------- بدء من جديد (إعادة ضبط المصنع) ----------
   يمسح كل بيانات المحل المحلية (أصناف/مخزون، فواتير بيع وشراء، ديون آجل وتسديدات،
   مصروفات، حركات خزينة) بعد تأكيد مكتوب. لا يمس التطبيق المثبت ولا توقيعه.
   زر النسخة يستخدم نفس مسار التصدير المجرب — نجاح الكتابة على الهاتف يؤكده onBackupExported */
$("reset-open").onclick = () => { $("reset-word").value = ""; openModal("modal-reset"); };
$("reset-backup").onclick = () => { $("backup-export").click(); };
$("reset-confirm").onclick = () => {
  if ($("reset-word").value.trim() !== "مسح") return toast("اكتب كلمة مسح للتأكيد");
  /* عند فشل الحفظ (مثلا امتلاء التخزين) يسترجع mutate قاعدة البيانات، ونسترجع هنا
     السلتين المفتوحتين حتى لا يُمسح شيء — لا في الذاكرة ولا في التخزين */
  const savedCart = cart, savedPcart = pcart;
  if (!mutate(() => {
    db = { products: [], moves: [], meta: {}, debts: [] };
    cart = []; pcart = [];
  })) { cart = savedCart; pcart = savedPcart; renderAll(); return; }
  closeModals(); renderAll(); toast("تم مسح كل البيانات — التطبيق كأنه جديد");
};

/* ---------- الماسح ---------- */
const RETAIL_FORMATS = [
  Html5QrcodeSupportedFormats.EAN_13, Html5QrcodeSupportedFormats.EAN_8,
  Html5QrcodeSupportedFormats.UPC_A, Html5QrcodeSupportedFormats.UPC_E,
  Html5QrcodeSupportedFormats.CODE_128, Html5QrcodeSupportedFormats.CODE_39,
  Html5QrcodeSupportedFormats.CODE_93, Html5QrcodeSupportedFormats.ITF,
  Html5QrcodeSupportedFormats.CODABAR
];
/* توافق إطارات متتالية: لا يُقبل كود قبل قراءته متطابقا في 3 إطارات متتالية.
   السبب: قراءات الكاميرا الحية قد تخطئ رقمين مع اجتياز checksum (حالة موثقة لدى المستخدم)،
   وتطابق 3 إطارات متتالية على نفس القيمة يسقط الأخطاء العشوائية ويثبت القراءة الصحيحة */
const SCAN_CONSENSUS = 3;
let scanConsensus = { code: null, count: 0 };
function onScanFrame(code, accept) {
  if (scanConsensus.code === code) scanConsensus.count++;
  else scanConsensus = { code, count: 1 };
  if (scanConsensus.count >= SCAN_CONSENSUS) accept(code);
}
function openScan(mode) {
  scanMode = mode;
  scanConsensus = { code: null, count: 0 };
  openModal("modal-scan");
  if (typeof Html5Qrcode === "undefined") { toast("مكتبة الماسح غير محملة"); return; }
  /* باركود المنتجات الخطي فقط — بدون QR حتى لا يلتقط رابط موقع مطبوع على العبوة */
  scanner = new Html5Qrcode("scan-view", { formatsToSupport: RETAIL_FORMATS });
  scanner.start({ facingMode: "environment" }, { fps: 10, qrbox: { width: 260, height: 160 } },
    code => {
      /* يغلق نافذة المسح فقط: في وضع تسجيل صنف يجب أن يبقى نموذج الصنف مفتوحا بمدخلاته */
      onScanFrame(code, c => stopScan(() => {
        document.getElementById("modal-scan").classList.remove("open");
        handleScannedCode(c);
      }));
    }, () => {}).catch(() => { toast("تعذر فتح الكاميرا"); document.getElementById("modal-scan").classList.remove("open"); });
}
function handleScannedCode(code) {
  if (/^(https?:|www\.)|:\/\//i.test(String(code).trim())) {
    toast("ده كود QR لموقع إلكتروني مش باركود منتج — وجّه الكاميرا للخطوط الطويلة المطبوعة");
    return;
  }
  if (scanMode === "sale" || scanMode === "purch") {
    const matches = findBarcodeCollisions(code);
    if (matches.length > 1) {
      toast("الباركود يطابق أكثر من صنف: " + matches.map(p => p.name).join("، ") + " — راجع الأصناف");
    } else if (matches.length === 1) {
      if (scanMode === "purch") {
        const p = matches[0];
        const ex = pcart.find(l => l.id === p.id);
        if (ex) ex.qty += 1; else pcart.push({ id: p.id, qty: 1, cost: p.buy || 0 });
        renderPcart();
      } else {
        addToCart(matches[0].id, true);
      }
    } else if (confirm("الباركود " + code + " غير مسجل. إضافة صنف جديد بهذا الباركود؟")) {
      openProductForm._barcode = code;
      document.querySelector('[data-screen="products"]').click();
      openProductForm(null);
    }
  } else {
    $("pf-barcode").value = normCode(code);
  }
}
function stopScan(cb) {
  if (scanner) { scanner.stop().then(cb).catch(cb); scanner = null; } else cb();
}
$("sale-scan").onclick = () => openScan("sale");
$("purch-scan").onclick = () => openScan("purch");
$("pf-scan").onclick = () => openScan("product");

/* ---------- نوافذ ---------- */
function openModal(id) { $(id).classList.add("open"); }
function closeModals() {
  stopScan(() => {});
  document.querySelectorAll(".modal").forEach(m => m.classList.remove("open"));
}
document.querySelectorAll("[data-close]").forEach(b => b.onclick = closeModals);

/* ---------- عرض عام ---------- */
function renderAll() {
  const bal = balance();
  $("cash-chip").textContent = "الخزينة: " + fmt(bal) + " ج";
  $("cash-balance").textContent = fmt(bal) + " ج";
  renderProducts(); renderCart(); renderMoves(); renderExpenses(); renderReport(); renderPeriod(); renderDebts(); renderPcart(); renderPurchList();
}
renderAll();

$("share-low").onclick = () => {
  const low = db.products.filter(p => !p.archived && isLow(p));
  if (!low.length) return;
  const text = "نواقص ابوباشا للمنظفات — " + dateStr(Date.now()) + "\n" +
    low.map(p => p.name + " — المتبقي " + qtyFmt(p.stock) + " " + unitName(p.unit)).join("\n");
  if (bridge) bridge.shareText(text);
  else if (navigator.clipboard) { navigator.clipboard.writeText(text); toast("تم نسخ قائمة النواقص"); }
};
