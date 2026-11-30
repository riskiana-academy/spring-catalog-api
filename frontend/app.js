const API_BASE_URL = 'http://localhost:8080/api/products';
const productForm = document.getElementById('productForm');
const tableBody = document.getElementById('productTableBody');
const alertBox = document.getElementById('alertBox');
const submitButton = document.getElementById('submitButton');
let alertTimeout;

function showAlert(message, type) {
    clearTimeout(alertTimeout);
    alertBox.textContent = message;
    alertBox.className = `alert alert-${type}`;
    alertTimeout = setTimeout(() => alertBox.classList.add('d-none'), 4000);
}

async function errorMessage(response) {
    const contentType = response.headers.get('content-type') || '';
    if (contentType.includes('application/json')) {
        const body = await response.json();
        if (body && typeof body === 'object') {
            const messages = Object.values(body).filter(value => typeof value === 'string');
            if (messages.length) {
                return messages.join(', ');
            }
        }
    }
    return `Server mengembalikan HTTP ${response.status}`;
}

async function loadProducts() {
    try {
        const response = await fetch(API_BASE_URL);
        if (!response.ok) {
            throw new Error(await errorMessage(response));
        }
        const products = await response.json();
        tableBody.replaceChildren();
        if (products.length === 0) {
            const row = tableBody.insertRow();
            const cell = row.insertCell();
            cell.colSpan = 3;
            cell.className = 'text-center text-muted py-3';
            cell.textContent = 'Belum ada data produk di database.';
            return;
        }
        products.forEach(product => {
            const row = tableBody.insertRow();
            row.insertCell().textContent = product.id;
            row.insertCell().textContent = product.name;
            row.insertCell().textContent = `Rp ${product.price.toLocaleString('id-ID')}`;
        });
    } catch (error) {
        showAlert(`Gagal mengambil produk: ${error.message}`, 'danger');
    }
}

productForm.addEventListener('submit', async event => {
    event.preventDefault();
    const productData = {
        id: document.getElementById('productId').value.trim(),
        name: document.getElementById('productName').value.trim(),
        price: Number(document.getElementById('productPrice').value)
    };

    submitButton.disabled = true;
    try {
        const response = await fetch(API_BASE_URL, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(productData)
        });
        if (!response.ok) {
            throw new Error(await errorMessage(response));
        }
        const savedProduct = await response.json();
        productForm.reset();
        showAlert(`Berhasil! Produk '${savedProduct.name}' telah disimpan.`, 'success');
        await loadProducts();
    } catch (error) {
        showAlert(`Gagal menyimpan produk: ${error.message}`, 'danger');
    } finally {
        submitButton.disabled = false;
    }
});

document.getElementById('refreshButton').addEventListener('click', loadProducts);
loadProducts();
