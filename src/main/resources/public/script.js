const API = "";

let debounceTimer;
function debounce(fn, ms) {
  clearTimeout(debounceTimer);
  debounceTimer = setTimeout(fn, ms);
}

function toast(message, type = "success") {
  const el = document.getElementById("toast");
  el.textContent = message;
  el.style.background = type === "success" ? "#15803d" : "#dc2626";
  el.style.display = "block";
  setTimeout(() => { el.style.display = "none"; }, 3000);
}

async function request(path, opts = {}) {
  const res = await fetch(API + path, {
    headers: { "Content-Type": "application/json", ...opts.headers },
    ...opts,
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({ error: res.statusText }));
    throw new Error(err.error || "Request failed");
  }
  if (res.status === 204) return null;
  return res.json();
}

function loadSection(name) {
  document.querySelectorAll(".nav-link").forEach(a => a.classList.remove("active"));
  const active = document.querySelector(`[data-section="${name}"]`);
  if (active) active.classList.add("active");
  document.querySelectorAll(".section").forEach(s => s.classList.remove("active"));
  document.getElementById(name).classList.add("active");
  document.getElementById("page-title").textContent = name.charAt(0).toUpperCase() + name.slice(1);
  if (name === "dashboard") loadDashboard();
  if (name === "products") loadProducts();
  if (name === "categories") loadCategories();
  if (name === "customers") loadCustomers();
  if (name === "orders") loadOrders();
}

document.querySelectorAll(".nav-link").forEach(a => {
  a.addEventListener("click", (e) => { e.preventDefault(); loadSection(a.dataset.section); });
});

async function loadDashboard() {
  try {
    const stats = await request("/api/dashboard/stats");
    setText("stat-total-products", stats.totalProducts);
    setText("stat-total-customers", stats.totalCustomers);
    setText("stat-total-orders", stats.totalOrders);
    setText("stat-available-stock", stats.availableStock);
    setText("stat-total-sales", (stats.totalSales || 0).toFixed(2));
    setText("stat-low-stock", stats.lowStockCount);
    const low = await request("/api/dashboard/low-stock");
    renderLowStock(low);
  } catch (e) { toast(e.message, "error"); }
}

function setText(id, value) { const el = document.getElementById(id); if (el) el.textContent = value ?? "-"; }

async function renderLowStock(list) {
  const tbody = document.querySelector("#low-stock-table tbody");
  tbody.innerHTML = "";
  (list || []).forEach(p => {
    tbody.innerHTML += `<tr><td>${escapeHtml(p.name)}</td><td>${escapeHtml(p.category ? p.category.name : "-")}</td><td>${p.quantity}</td><td>${p.price}</td></tr>`;
  });
}

async function loadProducts() {
  try {
    const q = document.getElementById("product-search").value;
    const params = new URLSearchParams(q ? { name: q } : {}).toString();
    const list = await request("/api/products?" + params);
    renderProducts(list);
    await loadCategoryOptions("product-category");
  } catch (e) { toast(e.message, "error"); }
}

function renderProducts(list) {
  const tbody = document.querySelector("#products-table tbody");
  tbody.innerHTML = "";
  (list || []).forEach(p => {
    tbody.innerHTML += `
      <tr>
        <td>${p.id}</td>
        <td>${escapeHtml(p.name)}</td>
        <td>${escapeHtml(p.category ? p.category.name : "-")}</td>
        <td>${p.price}</td>
        <td>${p.quantity}</td>
        <td>
          <button class="btn" onclick="editProduct(${p.id}, '${escapeHtml(p.name)}', ${p.category ? p.category.id : ''}, ${p.price}, ${p.quantity})">Edit</button>
          <button class="btn btn-danger" onclick="deleteProduct(${p.id})">Delete</button>
        </td>
      </tr>`;
  });
}

async function loadCategories() {
  try {
    const list = await request("/api/categories");
    renderCategories(list);
  } catch (e) { toast(e.message, "error"); }
}

function renderCategories(list) {
  const tbody = document.querySelector("#categories-table tbody");
  tbody.innerHTML = "";
  (list || []).forEach(c => {
    tbody.innerHTML += `
      <tr>
        <td>${c.id}</td>
        <td>${escapeHtml(c.name)}</td>
        <td>${escapeHtml(c.description)}</td>
        <td>
          <button class="btn" onclick="editCategory(${c.id}, '${escapeHtml(c.name)}', '${escapeHtml(c.description)}')">Edit</button>
          <button class="btn btn-danger" onclick="deleteCategory(${c.id})">Delete</button>
        </td>
      </tr>`;
  });
}

async function loadCustomers() {
  try {
    const list = await request("/api/customers");
    renderCustomers(list);
    await loadCategoryOptions("order-customer", true);
  } catch (e) { toast(e.message, "error"); }
}

function renderCustomers(list) {
  const tbody = document.querySelector("#customers-table tbody");
  tbody.innerHTML = "";
  (list || []).forEach(c => {
    tbody.innerHTML += `
      <tr>
        <td>${c.id}</td>
        <td>${escapeHtml(c.name)}</td>
        <td>${escapeHtml(c.email)}</td>
        <td>${escapeHtml(c.phone)}</td>
        <td>${escapeHtml(c.address)}</td>
        <td>
          <button class="btn" onclick="editCustomer(${c.id}, '${escapeHtml(c.name)}', '${escapeHtml(c.email)}', '${escapeHtml(c.phone)}', '${escapeHtml(c.address)}')">Edit</button>
          <button class="btn btn-danger" onclick="deleteCustomer(${c.id})">Delete</button>
        </td>
      </tr>`;
  });
}

async function loadOrders() {
  try {
    const list = await request("/api/orders");
    renderOrders(list);
    await loadCategoryOptions("order-customer", true);
  } catch (e) { toast(e.message, "error"); }
}

function renderOrders(list) {
  const tbody = document.querySelector("#orders-table tbody");
  tbody.innerHTML = "";
  (list || []).forEach(o => {
    tbody.innerHTML += `
      <tr>
        <td>${o.id}</td>
        <td>${escapeHtml(o.customer ? o.customer.name : "-")}</td>
        <td>${o.status}</td>
        <td>${o.totalAmount}</td>
        <td>${o.orderDate ? o.orderDate.slice(0,16) : "-"}</td>
        <td>
          <button class="btn" onclick="viewOrder(${o.id})">View</button>
          <select onchange="updateOrderStatus(${o.id}, this.value)"><option value="PENDING" ${o.status==="PENDING"?"selected":""}>PENDING</option><option value="SHIPPED" ${o.status==="SHIPPED"?"selected":""}>SHIPPED</option><option value="DELIVERED" ${o.status==="DELIVERED"?"selected":""}>DELIVERED</option><option value="CANCELLED" ${o.status==="CANCELLED"?"selected":""}>CANCELLED</option></select>
          <button class="btn btn-danger" onclick="deleteOrder(${o.id})">Delete</button>
        </td>
      </tr>`;
  });
}

async function loadCategoryOptions(selectId, asCustomers = false) {
  const sel = document.getElementById(selectId);
  if (!sel) return;
  const isProduct = selectId === "product-category";
  try {
    const list = await request(isProduct ? "/api/categories" : "/api/customers");
    sel.innerHTML = "";
    (list || []).forEach(item => {
      sel.innerHTML += `<option value="${item.id}">${escapeHtml(isProduct ? item.name : item.name)}</option>`;
    });
  } catch (e) {}
}

function escapeHtml(t) { return String(t ?? "").replace(/[&<>"']/g, c => ({ "&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;" })[c]); }

function openProductModal() {
  document.getElementById("product-form").reset();
  document.getElementById("product-id").value = "";
  loadCategoryOptions("product-category");
  document.getElementById("product-modal").style.display = "flex";
}
function closeModal(id) { document.getElementById(id).style.display = "none"; }

async function saveProduct(e) {
  e.preventDefault();
  const id = document.getElementById("product-id").value;
  const body = {
    name: document.getElementById("product-name").value,
    category: { id: parseInt(document.getElementById("product-category").value) },
    price: parseFloat(document.getElementById("product-price").value),
    quantity: parseInt(document.getElementById("product-quantity").value),
  };
  try {
    if (id) await request("/api/products/" + id, { method: "PUT", body: JSON.stringify(body) });
    else await request("/api/products", { method: "POST", body: JSON.stringify(body) });
    closeModal("product-modal");
    toast("Product saved");
    loadProducts();
    loadDashboard();
  } catch (err) { toast(err.message, "error"); }
}

function editProduct(id, name, catId, price, qty) {
  document.getElementById("product-id").value = id;
  document.getElementById("product-name").value = name;
  document.getElementById("product-category").value = catId;
  document.getElementById("product-price").value = price;
  document.getElementById("product-quantity").value = qty;
  document.getElementById("product-modal").style.display = "flex";
}

async function deleteProduct(id) {
  if (!confirm("Delete this product?")) return;
  try {
    await request("/api/products/" + id, { method: "DELETE" });
    toast("Deleted");
    loadProducts();
    loadDashboard();
  } catch (err) { toast(err.message, "error"); }
}

async function saveCategory(e) {
  e.preventDefault();
  const id = document.getElementById("category-id").value;
  const body = { name: document.getElementById("category-name").value, description: document.getElementById("category-description").value };
  try {
    if (id) await request("/api/categories/" + id, { method: "PUT", body: JSON.stringify(body) });
    else await request("/api/categories", { method: "POST", body: JSON.stringify(body) });
    closeModal("category-modal");
    toast("Category saved");
    loadCategories();
    loadProducts();
  } catch (err) { toast(err.message, "error"); }
}
function openCategoryModal() { document.getElementById("category-form").reset(); document.getElementById("category-id").value = ""; document.getElementById("category-modal").style.display = "flex"; }
function editCategory(id, name, desc) { document.getElementById("category-id").value = id; document.getElementById("category-name").value = name; document.getElementById("category-description").value = desc; document.getElementById("category-modal").style.display = "flex"; }
async function deleteCategory(id) { if (!confirm("Delete category?")) return; try { await request("/api/categories/" + id, { method: "DELETE" }); toast("Deleted"); loadCategories(); loadProducts(); } catch (err) { toast(err.message, "error"); } }

async function saveCustomer(e) {
  e.preventDefault();
  const id = document.getElementById("customer-id").value;
  const body = { name: document.getElementById("customer-name").value, email: document.getElementById("customer-email").value, phone: document.getElementById("customer-phone").value, address: document.getElementById("customer-address").value };
  try {
    if (id) await request("/api/customers/" + id, { method: "PUT", body: JSON.stringify(body) });
    else await request("/api/customers", { method: "POST", body: JSON.stringify(body) });
    closeModal("customer-modal");
    toast("Customer saved");
    loadCustomers();
    loadDashboard();
  } catch (err) { toast(err.message, "error"); }
}
function openCustomerModal() { document.getElementById("customer-form").reset(); document.getElementById("customer-id").value = ""; document.getElementById("customer-modal").style.display = "flex"; }
function editCustomer(id, name, email, phone, address) { document.getElementById("customer-id").value = id; document.getElementById("customer-name").value = name; document.getElementById("customer-email").value = email; document.getElementById("customer-phone").value = phone; document.getElementById("customer-address").value = address; document.getElementById("customer-modal").style.display = "flex"; }
async function deleteCustomer(id) { if (!confirm("Delete customer?")) return; try { await request("/api/customers/" + id, { method: "DELETE" }); toast("Deleted"); loadCustomers(); loadDashboard(); } catch (err) { toast(err.message, "error"); } }

async function saveOrder(e) {
  e.preventDefault();
  const customerId = document.getElementById("order-customer").value;
  const items = [];
  document.querySelectorAll(".order-item-row").forEach(row => {
    const pid = row.querySelector(".item-product").value;
    const qty = row.querySelector(".item-qty").value;
    items.push({ productId: parseInt(pid), quantity: parseInt(qty) });
  });
  try {
    await request("/api/orders", { method: "POST", body: JSON.stringify({ customerId, items }) });
    closeModal("order-modal");
    toast("Order created");
    loadOrders();
    loadDashboard();
    loadProducts();
  } catch (err) { toast(err.message, "error"); }
}
function openOrderModal() {
  document.getElementById("order-form").reset();
  document.getElementById("order-items").innerHTML = `<div class="order-item-row"><select class="item-product" required></select><input type="number" class="item-qty" min="1" required placeholder="Qty"><button type="button" class="btn btn-danger" onclick="removeOrderItem(this)">Remove</button></div>`;
  document.getElementById("order-modal").style.display = "flex";
  loadCategoryOptions("order-customer", true);
  const sel = document.querySelector("#order-items .item-product");
  request("/api/products").then(list => {
    sel.innerHTML = (list || []).map(p => `<option value="${p.id}">${escapeHtml(p.name)} (${p.quantity} left)</option>`).join("");
  });
}
function addOrderItem() {
  const div = document.createElement("div");
  div.className = "order-item-row";
  div.innerHTML = `<select class="item-product" required></select><input type="number" class="item-qty" min="1" required placeholder="Qty"><button type="button" class="btn btn-danger" onclick="removeOrderItem(this)">Remove</button>`;
  request("/api/products").then(list => {
    div.querySelector(".item-product").innerHTML = (list || []).map(p => `<option value="${p.id}">${escapeHtml(p.name)} (${p.quantity} left)</option>`).join("");
  });
  document.getElementById("order-items").appendChild(div);
}
function removeOrderItem(btn) {
  const rows = document.querySelectorAll(".order-item-row");
  if (rows.length > 1) btn.closest(".order-item-row").remove();
}
async function updateOrderStatus(id, status) { try { await request("/api/orders/" + id + "/status", { method: "PUT", body: JSON.stringify({ status }) }); toast("Status updated"); loadOrders(); } catch (err) { toast(err.message, "error"); } }
async function deleteOrder(id) { if (!confirm("Delete order?")) return; try { await request("/api/orders/" + id, { method: "DELETE" }); toast("Deleted"); loadOrders(); loadDashboard(); } catch (err) { toast(err.message, "error"); } }
async function viewOrder(id) {
  try {
    const o = await request("/api/orders/" + id);
    alert("Order #" + o.id + "\nCustomer: " + (o.customer ? o.customer.name : "-") + "\nStatus: " + o.status + "\nTotal: " + o.totalAmount + "\nItems: " + (o.items || []).map(i => i.product.name + " x" + i.quantity).join(", "));
  } catch (err) { toast(err.message, "error"); }
}

loadSection("dashboard");