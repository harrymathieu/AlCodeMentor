#!/bin/bash

# ==========================================
# CONFIGURATION (Basée sur le dossier backend)
# ==========================================
NATIVE_LIBS_DIR="native-libs"
TARGET_FILE="$NATIVE_LIBS_DIR/libjllama.so"
SIGNATURE_FILE="$NATIVE_LIBS_DIR/.gpu_signature"
BUILD_DIR="../temp_llama_build_gpu"

# Couleurs
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

echo -e "${YELLOW}=== SETUP GPU (Context: Backend) ===${NC}"

# ==========================================
# 1. DÉTECTION DU GPU ACTUEL
# ==========================================
if ! command -v nvcc &> /dev/null; then
    echo -e "${YELLOW}⚠️  NVCC introuvable. Mode CPU uniquement.${NC}"
    exit 0
fi

# On récupère le nom unique de la carte graphique (ex: "NVIDIA GeForce RTX 3050")
CURRENT_GPU_NAME=$(nvidia-smi --query-gpu=name --format=csv,noheader 2>/dev/null | head -n 1)

if [ -z "$CURRENT_GPU_NAME" ]; then
    echo -e "${RED}⚠️  Impossible d'identifier le GPU via nvidia-smi. On force la compilation par sécurité.${NC}"
    CURRENT_GPU_NAME="UNKNOWN_GPU"
else
    echo -e "🔍 GPU Détecté : ${GREEN}$CURRENT_GPU_NAME${NC}"
fi

# ==========================================
# 2. VÉRIFICATION INTELLIGENTE
# ==========================================
NEED_COMPILE=true

if [ -f "$TARGET_FILE" ] && [ -f "$SIGNATURE_FILE" ]; then
    STORED_GPU_NAME=$(cat "$SIGNATURE_FILE")

    if [ "$CURRENT_GPU_NAME" == "$STORED_GPU_NAME" ]; then
        echo -e "${GREEN}✅ La librairie est déjà compilée pour ce GPU ($STORED_GPU_NAME).${NC}"
        echo -e "🚀 Skip compilation."
        exit 0
    else
        echo -e "${YELLOW}🔄 Changement de GPU détecté !${NC}"
        echo -e "   Ancien : $STORED_GPU_NAME"
        echo -e "   Actuel : $CURRENT_GPU_NAME"
        echo -e "   ➡️  Recompilation nécessaire..."
        NEED_COMPILE=true
    fi
elif [ -f "$TARGET_FILE" ]; then
    echo -e "${YELLOW}⚠️  Fichier trouvé mais sans signature. On recompile par sécurité.${NC}"
else
    echo -e "✨ Première installation détectée."
fi

# ==========================================
# 3. NETTOYAGE
# ==========================================
if [ -d "$BUILD_DIR" ]; then rm -rf "$BUILD_DIR"; fi
mkdir -p "$NATIVE_LIBS_DIR"
PROJECT_ROOT=$(pwd)

# ==========================================
# 4. COMPILATION
# ==========================================
echo -e "📥 Clonage dans $BUILD_DIR..."
git clone https://github.com/kherud/java-llama.cpp.git "$BUILD_DIR" -q

cd "$BUILD_DIR" || exit

echo -e "☕ Compilation Java..."
mvn compile -DskipTests -q > /dev/null

echo -e "🛠️  Configuration CMake..."
mkdir build && cd build
cmake .. -DJLLAMA_BUILD_JNI=ON -DGGML_CUDA=ON > /dev/null

echo -e "🚀 Compilation Native (Patience...)"
cmake --build . --config Release -j 4

if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Erreur de compilation.${NC}"
    exit 1
fi

# ==========================================
# 5. RÉCUPÉRATION & SIGNATURE
# ==========================================
echo -e "📦 Recherche du fichier généré..."
cd ..
LIB_FOUND=$(find . -name "libjllama.so" | head -n 1)

if [ -z "$LIB_FOUND" ]; then
    echo -e "${RED}❌ Fichier introuvable.${NC}"
    exit 1
fi

echo -e "🚚 Installation..."
cp "$LIB_FOUND" "$PROJECT_ROOT/$TARGET_FILE"

# === LA TOUCHE MAGIQUE : ON SAUVEGARDE LE NOM DU GPU ===
echo "$CURRENT_GPU_NAME" > "$PROJECT_ROOT/$SIGNATURE_FILE"

# ==========================================
# 6. FIN
# ==========================================
cd "$PROJECT_ROOT"
rm -rf "$BUILD_DIR"

echo -e "${GREEN}✅ SUCCÈS ! Optimisé pour : $CURRENT_GPU_NAME${NC}"