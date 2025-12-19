#!/bin/bash

# ==========================================
# CONFIGURATION (Basée sur le dossier backend)
# ==========================================
# On part du principe qu'on est DANS rabetranosidi-backend
NATIVE_LIBS_DIR="native-libs"
TARGET_FILE="$NATIVE_LIBS_DIR/libjllama.so"

# On construit le dossier temporaire UN NIVEAU AU-DESSUS (../)
# pour ne pas polluer le code source du backend
BUILD_DIR="../temp_llama_build_gpu"

# Couleurs
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

echo -e "${YELLOW}=== SETUP GPU (Context: Backend) ===${NC}"
echo -e "📂 Dossier actuel : $(pwd)"

# ==========================================
# 0. VÉRIFICATION D'EXISTENCE
# ==========================================
if [ -f "$TARGET_FILE" ]; then
    echo -e "${GREEN}✅ Le fichier libjllama.so existe déjà.${NC}"
    exit 0
fi

# ==========================================
# 1. DÉTECTION GPU
# ==========================================
if ! command -v nvcc &> /dev/null; then
    echo -e "${YELLOW}⚠️  NVCC introuvable. Mode CPU uniquement.${NC}"
    exit 0
fi

echo -e "${GREEN}✅ CUDA détecté. On lance la compilation...${NC}"

# ==========================================
# 2. NETTOYAGE
# ==========================================
# Nettoyage de l'ancien build s'il a planté
if [ -d "$BUILD_DIR" ]; then rm -rf "$BUILD_DIR"; fi
mkdir -p "$NATIVE_LIBS_DIR"

# Sauvegarde du chemin absolu du backend pour le retour
PROJECT_ROOT=$(pwd)

# ==========================================
# 3. COMPILATION
# ==========================================
echo -e "📥 Clonage dans $BUILD_DIR..."
git clone https://github.com/kherud/java-llama.cpp.git "$BUILD_DIR" -q

cd "$BUILD_DIR" || exit

echo -e "☕ Compilation Java (Pré-requis)..."
mvn compile -DskipTests -q

echo -e "🛠️  Configuration CMake..."
mkdir build && cd build
cmake .. -DJLLAMA_BUILD_JNI=ON -DGGML_CUDA=ON > /dev/null

echo -e "🚀 Compilation Native (Patience...)"
cmake --build . --config Release -j 4

if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Erreur de compilation.${NC}"
    # On reste dans le dossier pour que tu puisses voir les logs si besoin
    exit 1
fi

# ==========================================
# 4. RÉCUPÉRATION (Le fix du "find")
# ==========================================
echo -e "📦 Recherche du fichier généré..."

# IMPORTANT : On remonte du dossier 'build' vers la racine du clone
cd ..

# On cherche le fichier .so partout (build, src, resources...)
LIB_FOUND=$(find . -name "libjllama.so" | head -n 1)

if [ -z "$LIB_FOUND" ]; then
    echo -e "${RED}❌ Fichier introuvable. Voici ce qu'on a généré :${NC}"
    find . -name "*.so"
    exit 1
fi

echo -e "🚚 Copie vers le projet..."
cp "$LIB_FOUND" "$PROJECT_ROOT/$TARGET_FILE"

# ==========================================
# 5. MÉNAGE
# ==========================================
cd "$PROJECT_ROOT"
rm -rf "$BUILD_DIR"

echo -e "${GREEN}✅ SUCCÈS ! Installation terminée dans $TARGET_FILE${NC}"