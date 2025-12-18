#!/bin/bash

# ==========================================
# CONFIGURATION
# ==========================================
BACKEND_DIR="rabetranosidi-backend"
NATIVE_LIBS_DIR="$BACKEND_DIR/native-libs"
TARGET_FILE="$NATIVE_LIBS_DIR/libjllama.so"
BUILD_DIR="temp_llama_build"

# Couleurs pour les logs
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${YELLOW}=== SETUP GPU AUTOMATIQUE POUR QUARKUS + LLAMA ===${NC}"

# ==========================================
# 0. VÉRIFICATION D'EXISTENCE (L'optimisation)
# ==========================================
if [ -f "$TARGET_FILE" ]; then
    echo -e "${GREEN}✅ Le fichier libjllama.so existe déjà dans native-libs.${NC}"
    echo -e "   Pas besoin de recompiler. Si tu veux forcer la mise à jour, supprime le fichier et relance."
    exit 0
fi

# ==========================================
# 1. DÉTECTION DU GPU & CUDA
# ==========================================
echo -e "🔍 Vérification de l'environnement..."

if ! command -v nvcc &> /dev/null; then
    echo -e "${YELLOW}⚠️  NVCC (Compilateur CUDA) introuvable.${NC}"
    echo -e "   Cela signifie probablement que CUDA Toolkit n'est pas installé ou pas dans le PATH."
    echo -e "   ➡️  Passage en mode CPU uniquement (Pas de compilation)."
    exit 0
fi

CUDA_VERSION=$(nvcc --version | grep "release" | awk '{print $6}' | cut -c 2-)
echo -e "${GREEN}✅ CUDA détecté (Version $CUDA_VERSION)${NC}"

# ==========================================
# 2. PRÉPARATION DES DOSSIERS
# ==========================================
# On nettoie les anciennes compilations pour éviter les conflits
if [ -d "$BUILD_DIR" ]; then
    echo "🧹 Nettoyage du dossier temporaire..."
    rm -rf "$BUILD_DIR"
fi

mkdir -p "$NATIVE_LIBS_DIR"

# ==========================================
# 3. CLONE & COMPILATION
# ==========================================
echo -e "📥 Clonage de java-llama.cpp (Wrapper Java)..."
git clone https://github.com/kherud/java-llama.cpp.git "$BUILD_DIR"

cd "$BUILD_DIR" || exit

echo -e "☕ Compilation des sources Java (Nécessaire pour CMake)..."
# On compile juste le Java pour avoir OSInfo.class
mvn compile -DskipTests -q
if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Erreur lors de la compilation Maven.${NC}"
    exit 1
fi

echo -e "🛠️  Configuration CMake (Activation CUDA)..."
mkdir build && cd build
cmake .. -DJLLAMA_BUILD_JNI=ON -DGGML_CUDA=ON

echo -e "🚀 Lancement de la compilation Native (Ceci peut prendre 1-2 min)..."
cmake --build . --config Release -j 4

if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Erreur lors de la compilation native.${NC}"
    exit 1
fi

# ==========================================
# 4. INSTALLATION
# ==========================================
echo -e "📦 Recherche du fichier libjllama.so..."
LIB_FILE=$(find . -name "libjllama.so" | head -n 1)

if [ -z "$LIB_FILE" ]; then
    echo -e "${RED}❌ Impossible de trouver libjllama.so après compilation.${NC}"
    exit 1
fi

# On remonte à la racine pour copier
cd ../.. # Sort de build et temp_llama_build

echo -e "🚚 Installation vers $NATIVE_LIBS_DIR..."
cp "$BUILD_DIR/build/$LIB_FILE" "$NATIVE_LIBS_DIR/"

# ==========================================
# 5. NETTOYAGE & FIN
# ==========================================
echo "🧹 Suppression des fichiers temporaires..."
rm -rf "$BUILD_DIR"

echo -e "${GREEN}==============================================${NC}"
echo -e "${GREEN}✅ SUCCÈS ! La librairie GPU est installée.${NC}"
echo -e "${GREEN}==============================================${NC}"
echo -e "Rappel : Pour lancer l'application avec Java 21+ :"
echo -e "1. ${YELLOW}export MAVEN_OPTS=\"--add-opens java.base/java.lang=ALL-UNNAMED\"${NC}"
echo -e "2. ${YELLOW}mvn clean quarkus:dev${NC}"
