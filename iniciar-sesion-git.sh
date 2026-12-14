#!/bin/bash
# ==============================================================================
# Script: iniciar-sesion-git.sh
# Propósito: Configurar credenciales temporales de Git de forma local y segura
#            sin guardar contraseñas ni tokens en el disco de la PC.
# ==============================================================================

set -e

echo "=== Configuración de Sesión Temporal de Git ==="

# 1. Verificar si la carpeta actual es un repositorio Git
if [ ! -d ".git" ]; then
    echo "(!) La carpeta actual no es un repositorio Git."
    read -p "¿Deseas inicializarlo ahora con 'git init'? (s/n): " INIT_GIT
    if [[ "$INIT_GIT" =~ ^[sS]$ ]]; then
        git init
        echo "(✓) Repositorio inicializado."
    else
        echo "Operación cancelada. Ejecuta este script dentro de tu repositorio Git."
        exit 1
    fi
fi

# 2. Solicitar datos de autoría para los commits
echo ""
echo "Ingresa tus datos para los commits (se guardarán SOLO en este proyecto):"
read -p "Nombre (ej. Juan Perez): " GIT_NAME
read -p "Correo (ej. juan@gmail.com): " GIT_EMAIL

if [ -n "$GIT_NAME" ] && [ -n "$GIT_EMAIL" ]; then
    git config --local user.name "$GIT_NAME"
    git config --local user.email "$GIT_EMAIL"
    echo "(✓) Autor configurado a nivel local."
else
    echo "(!) Nombre o correo vacíos. No se configuró el autor."
fi

# 3. Configurar el gestor de credenciales seguro
echo ""
echo "Selecciona el modo de seguridad para tus credenciales al hacer push:"
echo "  1) Máxima seguridad: NUNCA guardar en disco ni en memoria (pedirá token en cada push)."
echo "  2) Sesión temporal en RAM: Guardar solo en memoria RAM por 1 hora (se borra sola o al reiniciar)."
read -p "Opción [1 o 2] (por defecto 1): " MODO_CRED

if [ "$MODO_CRED" = "2" ]; then
    git config --local credential.helper "cache --timeout=3600"
    echo "(✓) Credenciales guardadas SOLO en memoria RAM por 60 minutos."
else
    # Sobrescribe cualquier credential helper global dejándolo vacío para este repo
    git config --local credential.helper ""
    echo "(✓) Almacenamiento de credenciales DESACTIVADO (se te solicitará el token en cada push)."
fi

# 4. Verificar configuración resultante
echo ""
echo "=== Resumen de Configuración Local ==="
echo "user.name:         $(git config --local user.name || echo 'No configurado')"
echo "user.email:        $(git config --local user.email || echo 'No configurado')"
echo "credential.helper: $(git config --local credential.helper || echo 'Ninguno (seguro)')"
echo "======================================="
echo "(✓) ¡Listo! Cuando hagas 'git push', usa tu usuario de GitHub y tu Personal Access Token (PAT) como contraseña."
