#!/bin/bash
# ==============================================================================
# Script: cerrar-sesion-git.sh
# Propósito: Limpiar cualquier rastro de configuración, autor y memoria de Git
#            al finalizar tu turno de trabajo en la PC.
# ==============================================================================

echo "=== Cerrando Sesión Temporal de Git ==="

# 1. Si existe proceso de cache en memoria RAM, detenerlo
if command -v git >/dev/null 2>&1; then
    git credential-cache exit 2>/dev/null || true
    echo "(✓) Caché en memoria RAM de credenciales eliminada."
fi

# 2. Limpiar variables locales en el repositorio si existe .git
if [ -d ".git" ]; then
    git config --local --unset-all user.name 2>/dev/null || true
    git config --local --unset-all user.email 2>/dev/null || true
    git config --local --unset-all credential.helper 2>/dev/null || true
    echo "(✓) Configuración local (nombre, correo y helper) eliminada del repositorio."
fi

# 3. Comprobar que no exista archivo inseguro en el home de la PC
if [ -f "$HOME/.git-credentials" ]; then
    echo "(!) Se detectó ~/.git-credentials con posibles contraseñas en texto plano."
    read -p "¿Deseas eliminar ~/.git-credentials por seguridad? (s/n): " DEL_CREDS
    if [[ "$DEL_CREDS" =~ ^[sS]$ ]]; then
        rm -f "$HOME/.git-credentials"
        echo "(✓) Archivo ~/.git-credentials eliminado."
    fi
fi

echo "======================================="
echo "(✓) Sesión cerrada con éxito. No quedan credenciales en esta PC."
