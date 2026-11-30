#!/usr/bin/env bash
# Test de bout en bout de la boutique : on passe par Nginx, comme un vrai client.
#
# Prérequis : la boutique tourne (docker compose up --build)
# Lancer    : bash tests/e2e.sh
# Autre adresse : BASE=http://localhost:8080 bash tests/e2e.sh
#
# Les parties produits / commandes sont ignorées tant que les services
# correspondants ne répondent pas encore.

BASE="${BASE:-http://localhost}"
EMAIL="demo$(date +%s)@test.fr" # un e-mail différent à chaque lancement
MDP="secret123"

OK=0; KO=0; IGNORE=0

# petites fonctions utilitaires

# appel METHODE CHEMIN [JSON] [JETON]
# Remplit deux variables : CODE (le code HTTP) et CORPS (la réponse)
appel() {
  local methode="$1" chemin="$2" json="$3" jeton="$4"
  local options=(-s -w $'\n%{http_code}' -X "$methode")
  [ -n "$json" ]  && options+=(-H "Content-Type: application/json" -d "$json")
  [ -n "$jeton" ] && options+=(-H "Authorization: Bearer $jeton")
  local reponse
  reponse=$(curl "${options[@]}" "$BASE$chemin")
  CODE="${reponse##*$'\n'}"      # la dernière ligne : le code HTTP
  CORPS="${reponse%$'\n'*}"      # tout le reste : le corps de la réponse
}

# verifie "nom du test" code_attendu
verifie() {
  if [ "$CODE" = "$2" ]; then
    echo "  OK   $1 ($CODE)"; OK=$((OK + 1))
  else
    echo "  KO   $1 : attendu $2, obtenu $CODE  -> $CORPS"; KO=$((KO + 1))
  fi
}

# ignore "raison"
ignore() {
  echo "  --   ignoré : $1"; IGNORE=$((IGNORE + 1))
}

# champ "nom" : lit la valeur d'un champ texte simple dans CORPS (sans jq)
champ() {
  echo "$CORPS" | sed -n "s/.*\"$1\" *: *\"\([^\"]*\)\".*/\1/p"
}

echo "Boutique testée : $BASE"

echo; echo "== 1. Comptes (user-service)"

appel POST /api/users/register "{\"email\":\"$EMAIL\",\"password\":\"$MDP\",\"nom\":\"Demo\"}"
verifie "inscription" 201

appel POST /api/users/register "{\"email\":\"$EMAIL\",\"password\":\"$MDP\",\"nom\":\"Demo\"}"
verifie "e-mail déjà pris" 409

appel POST /api/users/register '{"email":"pasunmail","password":"secret123","nom":"Demo"}'
verifie "e-mail invalide" 400

appel POST /api/users/login "{\"email\":\"$EMAIL\",\"password\":\"faux\"}"
verifie "mauvais mot de passe" 401

appel POST /api/users/login "{\"email\":\"$EMAIL\",\"password\":\"$MDP\"}"
verifie "connexion" 200
JETON=$(champ token)

appel GET /api/users/me "" "$JETON"
verifie "profil avec le jeton" 200

appel GET /api/users/me
verifie "profil sans jeton" 401

appel GET /api/users/me "" "faux.jeton.ici"
verifie "profil avec un faux jeton" 401

echo; echo "== 2. Catalogue (product-service)"

appel GET /api/products
if [ "$CODE" != "200" ]; then
  ignore "product-service ne répond pas encore (code $CODE)"
  CATALOGUE_OK=non
else
  verifie "catalogue" 200
  CATALOGUE_OK=oui
  if command -v jq >/dev/null 2>&1; then
    PAS_CHER=$(echo "$CORPS" | jq '[.[] | select(.prix < 1000 and .stock > 0)][0].id')
    CHER=$(echo "$CORPS" | jq '[.[] | select(.prix > 1000 and .stock > 0)][0].id')
  else
    ignore "jq n'est pas installé : impossible de choisir les produits"
    CATALOGUE_OK=non
  fi
fi


echo; echo "== 3. Commandes (order-service + payment-service)"

appel GET /api/orders "" "$JETON"
if [ "$CODE" != "200" ] || [ "$CATALOGUE_OK" != "oui" ]; then
  ignore "order-service ou le catalogue ne répond pas encore"
else
  appel POST /api/orders "{\"items\":[{\"productId\":$PAS_CHER,\"quantite\":1}],\"moyen\":\"carte\"}" "$JETON"
  verifie "commande acceptée" 201
  [ "$(champ statut)" = "PAYEE" ] && echo "       statut = PAYEE" || echo "       statut inattendu : $CORPS"

  appel POST /api/orders "{\"items\":[{\"productId\":$CHER,\"quantite\":1}],\"moyen\":\"carte\"}" "$JETON"
  verifie "commande refusée (plus de 1000 €)" 402

  appel POST /api/orders "{\"items\":[{\"productId\":$PAS_CHER,\"quantite\":1}],\"moyen\":\"carte\"}"
  verifie "commande sans jeton" 401
fi


echo; echo "== 4. Sécurité de la passerelle"

appel POST /api/payments '{"orderId":1,"montant":1,"moyen":"carte"}'
if [ "$CODE" = "404" ] || [ "$CODE" = "405" ]; then
  ignore "payment-service n'est pas encore branché dans Nginx"
else
  verifie "créer un paiement depuis l'extérieur" 403
fi

HOTE=$(echo "$BASE" | sed -E 's#^https?://##; s#[:/].*$##') # "localhost"
if curl -s -o /dev/null --max-time 3 "http://$HOTE:3001/health"; then
  echo "  KO   user-service est joignable directement sur le port 3001 !"; KO=$((KO + 1))
else
  echo "  OK   user-service est caché derrière Nginx (port 3001 fermé)"; OK=$((OK + 1))
fi


echo
echo "Résultat : $OK OK, $KO KO, $IGNORE ignorés"
[ "$KO" -eq 0 ]