let dealers = [];
let features = [];
let vehicles = [];

document.addEventListener("DOMContentLoaded", () => {
    loadAll();
});

async function loadAll() {
    await Promise.all([loadDealers(), loadFeatures()]);
    await Promise.all([loadVehicles(), loadOrders()]);
}

function switchTab(tab) {
    document.getElementById("customerView").classList.toggle("hidden", tab !== "customer");
    document.getElementById("adminView").classList.toggle("hidden", tab !== "admin");
    document.getElementById("tabCustomer").classList.toggle("active", tab === "customer");
    document.getElementById("tabAdmin").classList.toggle("active", tab === "admin");
    if (tab === "admin") {
        loadOrders();
    }
}

function showToast(message, isError = false) {
    const el = document.getElementById("toast");
    el.textContent = message;
    el.className = "toast " + (isError ? "err" : "ok");
    setTimeout(() => el.classList.add("hidden"), 3500);
}

async function apiFetch(url, options = {}) {
    const res = await fetch(url, {
        headers: { "Content-Type": "application/json" },
        ...options
    });
    if (!res.ok) {
        let msg = `Request failed (${res.status})`;
        try {
            const err = await res.json();
            if (err.message) msg = err.message;
        } catch (_) {}
        throw new Error(msg);
    }
    if (res.status === 204) return null;
    return res.json();
}

async function loadDealers() {
    dealers = await apiFetch("/api/dealers");
    const filter = document.getElementById("dealerFilter");
    const select = document.getElementById("vDealer");
    const list = document.getElementById("dealerList");

    filter.innerHTML = `<option value="">All Dealers</option>` +
        dealers.map(d => `<option value="${d.id}">${d.name} (${d.city})</option>`).join("");
    select.innerHTML = `<option value="">None</option>` +
        dealers.map(d => `<option value="${d.id}">${d.name}</option>`).join("");
    list.innerHTML = dealers.map(d =>
        `<span class="chip">${d.name} • ${d.city}</span>`
    ).join("");
}

async function loadFeatures() {
    features = await apiFetch("/api/features");
    const box = document.getElementById("featureCheckboxes");
    const list = document.getElementById("featureList");

    box.innerHTML = features.map(f => `
        <label class="checkbox-item">
            <input type="checkbox" name="featureIds" value="${f.id}">
            <span>${f.name}</span>
        </label>
    `).join("");
    list.innerHTML = features.map(f => `<span class="chip">${f.name}</span>`).join("");
}

async function loadVehicles() {
    const search = document.getElementById("searchInput").value.trim();
    const status = document.getElementById("statusFilter").value;
    const dealerId = document.getElementById("dealerFilter").value;
    const params = new URLSearchParams();
    if (search) params.append("search", search);
    if (status) params.append("status", status);
    if (dealerId) params.append("dealerId", dealerId);

    vehicles = await apiFetch(`/api/vehicles?${params.toString()}`);
    renderCustomerGrid();
    renderAdminTable();
}

function renderCustomerGrid() {
    const grid = document.getElementById("vehicleGrid");
    if (!vehicles.length) {
        grid.innerHTML = `<div class="panel">No vehicles found.</div>`;
        return;
    }
    grid.innerHTML = vehicles.map(v => {
        const canReserve = v.status === "AVAILABLE";
        const canBuy = v.status === "AVAILABLE" || v.status === "RESERVED";
        const featHtml = (v.features || []).map(f => `<span class="chip">${f.name}</span>`).join("");
        return `
        <article class="card">
            <div class="card-header">
                <div>
                    <div class="card-title">${v.brand} ${v.model}</div>
                    <div class="meta">Year: ${v.productionYear} • Dealer: ${v.dealerName || "—"}</div>
                </div>
                <span class="badge ${v.status}">${v.status}</span>
            </div>
            <div class="price">$${Number(v.price).toLocaleString()}</div>
            <div class="features">${featHtml || '<span class="meta">No extra features</span>'}</div>
            <div class="card-actions">
                <button class="btn secondary" ${!canReserve ? "disabled" : ""} onclick="openOrderModal(${v.id}, 'RESERVE', '${v.brand} ${v.model}')">Reserve</button>
                <button class="btn primary" ${!canBuy ? "disabled" : ""} onclick="openOrderModal(${v.id}, 'BUY', '${v.brand} ${v.model}')">Buy Now</button>
            </div>
        </article>`;
    }).join("");
}

function renderAdminTable() {
    const tbody = document.getElementById("adminVehicleTable");
    tbody.innerHTML = vehicles.map(v => `
        <tr>
            <td>${v.id}</td>
            <td><strong>${v.brand} ${v.model}</strong></td>
            <td>${v.productionYear}</td>
            <td>$${Number(v.price).toLocaleString()}</td>
            <td>${v.dealerName || "—"}</td>
            <td>${(v.features || []).map(f => f.name).join(", ") || "—"}</td>
            <td><span class="badge ${v.status}">${v.status}</span></td>
            <td>
                <button class="btn small secondary" onclick="editVehicle(${v.id})">Edit</button>
                <button class="btn small danger" onclick="deleteVehicle(${v.id})">Delete</button>
            </td>
        </tr>
    `).join("");
}

function resetFilters() {
    document.getElementById("searchInput").value = "";
    document.getElementById("statusFilter").value = "";
    document.getElementById("dealerFilter").value = "";
    loadVehicles();
}

function editVehicle(id) {
    const v = vehicles.find(x => x.id === id);
    if (!v) return;
    document.getElementById("vehicleFormTitle").textContent = `Edit Vehicle #${v.id}`;
    document.getElementById("vehicleId").value = v.id;
    document.getElementById("vBrand").value = v.brand;
    document.getElementById("vModel").value = v.model;
    document.getElementById("vYear").value = v.productionYear;
    document.getElementById("vPrice").value = v.price;
    document.getElementById("vStatus").value = v.status;
    document.getElementById("vDealer").value = v.dealerId || "";
    const selected = new Set((v.features || []).map(f => String(f.id)));
    document.querySelectorAll('input[name="featureIds"]').forEach(cb => {
        cb.checked = selected.has(cb.value);
    });
}

function resetVehicleForm() {
    document.getElementById("vehicleFormTitle").textContent = "Add Vehicle";
    document.getElementById("vehicleForm").reset();
    document.getElementById("vehicleId").value = "";
}

async function saveVehicle(e) {
    e.preventDefault();
    const id = document.getElementById("vehicleId").value;
    const featureIds = Array.from(document.querySelectorAll('input[name="featureIds"]:checked'))
        .map(cb => Number(cb.value));
    const dealerVal = document.getElementById("vDealer").value;
    const payload = {
        brand: document.getElementById("vBrand").value,
        model: document.getElementById("vModel").value,
        productionYear: Number(document.getElementById("vYear").value),
        price: Number(document.getElementById("vPrice").value),
        status: document.getElementById("vStatus").value,
        dealerId: dealerVal ? Number(dealerVal) : null,
        featureIds
    };
    try {
        if (id) {
            await apiFetch(`/api/vehicles/${id}`, { method: "PUT", body: JSON.stringify(payload) });
            showToast("Vehicle updated");
        } else {
            await apiFetch("/api/vehicles", { method: "POST", body: JSON.stringify(payload) });
            showToast("Vehicle created");
        }
        resetVehicleForm();
        await loadVehicles();
    } catch (err) {
        showToast(err.message, true);
    }
}

async function deleteVehicle(id) {
    if (!confirm("Delete this vehicle?")) return;
    try {
        await apiFetch(`/api/vehicles/${id}`, { method: "DELETE" });
        showToast("Vehicle deleted");
        await loadVehicles();
        await loadOrders();
    } catch (err) {
        showToast(err.message, true);
    }
}

async function createDealer(e) {
    e.preventDefault();
    try {
        await apiFetch("/api/dealers", {
            method: "POST",
            body: JSON.stringify({
                name: document.getElementById("dName").value,
                city: document.getElementById("dCity").value,
                phone: document.getElementById("dPhone").value
            })
        });
        document.getElementById("dealerForm").reset();
        showToast("Dealer added");
        await loadDealers();
    } catch (err) {
        showToast(err.message, true);
    }
}

async function createFeature(e) {
    e.preventDefault();
    try {
        await apiFetch("/api/features", {
            method: "POST",
            body: JSON.stringify({ name: document.getElementById("fName").value })
        });
        document.getElementById("featureForm").reset();
        showToast("Feature added");
        await loadFeatures();
    } catch (err) {
        showToast(err.message, true);
    }
}

function openOrderModal(vehicleId, type, label) {
    document.getElementById("orderVehicleId").value = vehicleId;
    document.getElementById("orderType").value = type;
    document.getElementById("orderModalTitle").textContent = `${type === "BUY" ? "Buy" : "Reserve"}: ${label}`;
    document.getElementById("orderSubmitBtn").textContent = type === "BUY" ? "Confirm Purchase" : "Confirm Reservation";
    document.getElementById("orderModal").classList.remove("hidden");
}

function closeOrderModal() {
    document.getElementById("orderModal").classList.add("hidden");
    document.getElementById("orderCustomerName").value = "";
    document.getElementById("orderCustomerPhone").value = "";
}

async function submitOrder(e) {
    e.preventDefault();
    const payload = {
        vehicleId: Number(document.getElementById("orderVehicleId").value),
        orderType: document.getElementById("orderType").value,
        customerName: document.getElementById("orderCustomerName").value,
        customerPhone: document.getElementById("orderCustomerPhone").value
    };
    try {
        await apiFetch("/api/orders", { method: "POST", body: JSON.stringify(payload) });
        closeOrderModal();
        showToast("Order submitted successfully!");
        await Promise.all([loadVehicles(), loadOrders()]);
    } catch (err) {
        showToast(err.message, true);
    }
}

async function loadOrders() {
    const orders = await apiFetch("/api/orders");
    const tbody = document.getElementById("adminOrderTable");
    if (!orders.length) {
        tbody.innerHTML = `<tr><td colspan="7">No orders yet.</td></tr>`;
        return;
    }
    tbody.innerHTML = orders.map(o => `
        <tr>
            <td>${o.id}</td>
            <td>${o.vehicleInfo || ("#" + o.vehicleId)}</td>
            <td>${o.customerName}</td>
            <td>${o.customerPhone}</td>
            <td>${o.orderType}</td>
            <td><span class="badge ${o.status}">${o.status}</span></td>
            <td>
                <button class="btn small primary" onclick="changeOrderStatus(${o.id}, 'APPROVED')">Approve</button>
                <button class="btn small danger" onclick="changeOrderStatus(${o.id}, 'CANCELLED')">Cancel</button>
            </td>
        </tr>
    `).join("");
}

async function changeOrderStatus(id, status) {
    try {
        await apiFetch(`/api/orders/${id}/status`, {
            method: "PATCH",
            body: JSON.stringify({ status })
        });
        showToast(`Order #${id} set to ${status}`);
        await Promise.all([loadOrders(), loadVehicles()]);
    } catch (err) {
        showToast(err.message, true);
    }
}
