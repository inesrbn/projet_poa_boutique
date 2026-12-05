const CLE_PANIER = "boutique_panier";
const CLE_JETON = "boutique_token";
const CLE_EMAIL = "boutique_email";

function getToken() {
  return localStorage.getItem(CLE_JETON);
}

function setSession(token, email) {
  localStorage.setItem(CLE_JETON, token);
  if (email) {
    localStorage.setItem(CLE_EMAIL, email);
  }
  updateNavAuth();
}

function clearSession() {
  localStorage.removeItem(CLE_JETON);
  localStorage.removeItem(CLE_EMAIL);
  updateNavAuth();
}

function getCart() {
  try {
    return JSON.parse(localStorage.getItem(CLE_PANIER)) || [];
  } catch {
    return [];
  }
}

function saveCart(items) {
  localStorage.setItem(CLE_PANIER, JSON.stringify(items));
  updateCartBadge();
}

function addToCart(produit) {
  const cart = getCart();
  const existing = cart.find((item) => item.productId === produit.id);
  if (existing) {
    existing.quantite += 1;
  } else {
    cart.push({
      productId: produit.id,
      nom: produit.nom,
      prix: Number(produit.prix),
      quantite: 1
    });
  }
  saveCart(cart);
}

function updateCartBadge() {
  const badge = document.getElementById("cart-count");
  if (!badge) return;
  const totalItems = getCart().reduce((sum, item) => sum + item.quantite, 0);
  badge.textContent = String(totalItems);
}

function updateNavAuth() {
  const authLink = document.getElementById("nav-compte");
  if (!authLink) return;
  const email = localStorage.getItem(CLE_EMAIL);
  authLink.textContent = getToken() && email ? `Compte (${email})` : "Compte";
}

function showMessage(elementId, text, type = "error") {
  const el = document.getElementById(elementId);
  if (!el) return;
  el.textContent = text;
  el.className = `alert ${type}`;
}

function clearMessage(elementId) {
  const el = document.getElementById(elementId);
  if (!el) return;
  el.textContent = "";
  el.className = "alert";
}

function formatErrorMessage(status, data, context = "order") {
  const serverMsg = data && (data.erreur || data.message);

  if (status === 401 || status === 403) {
    return "Utilisateur non connecté ou session expirée. Veuillez vous connecter dans la page Compte.";
  }
  if (status === 409) {
    return serverMsg || "Stock insuffisant pour un ou plusieurs articles du panier.";
  }
  if (status === 402) {
    return serverMsg || "Paiement refusé (montant supérieur à 1 000 € ou moyen refusé).";
  }
  if (status === 503 || status === 502 || status === 504) {
    return serverMsg || "Service indisponible temporairement. Veuillez réessayer dans un instant.";
  }
  if (status === 404) {
    return serverMsg || "Ressource introuvable.";
  }
  if (context === "auth" && status === 400) {
    return serverMsg || "Données invalides. Vérifiez vos champs.";
  }
  return serverMsg || `Une erreur est survenue (code ${status}).`;
}

async function fetchJson(url, options = {}) {
  try {
    const response = await fetch(url, options);
    let data = null;
    const contentType = response.headers.get("content-type") || "";
    if (contentType.includes("application/json")) {
      data = await response.json();
    } else {
      const text = await response.text();
      if (text) data = { message: text };
    }
    return { ok: response.ok, status: response.status, data };
  } catch {
    return {
      ok: false,
      status: 503,
      data: { erreur: "Service indisponible : impossible de joindre le serveur." }
    };
  }
}

function formatEuro(value) {
  return `${Number(value || 0).toFixed(2)} €`;
}

document.addEventListener("DOMContentLoaded", () => {
  updateCartBadge();
  updateNavAuth();
});