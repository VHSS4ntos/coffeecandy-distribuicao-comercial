#!/usr/bin/env bash
#
# Executável do Sistema de Distribuição e Representação Comercial.
# Compila automaticamente quando o .jar estiver ausente ou desatualizado.
#
# Uso:
#   ./executar.sh              # compila se necessário e abre o sistema
#   ./executar.sh --rebuild    # força recompilação antes de abrir
#
set -euo pipefail

DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$DIR"

JAR="target/distribuicao-comercial.jar"

if ! command -v java >/dev/null 2>&1; then
    echo "Erro: o Java 17 ou superior não está instalado ou não está no PATH." >&2
    exit 1
fi

precisa_compilar=false
if [[ ! -f "$JAR" ]]; then
    precisa_compilar=true
elif [[ "${1:-}" == "--rebuild" ]]; then
    precisa_compilar=true
elif find src pom.xml -newer "$JAR" -print -quit 2>/dev/null | grep -q .; then
    precisa_compilar=true
fi

if [[ "$precisa_compilar" == true ]]; then
    echo "Compilando o sistema..."
    if ! sh mvnw -q clean package; then
        echo "Erro: falha na compilação. Execute 'sh mvnw clean package' para ver os detalhes." >&2
        exit 1
    fi
fi

# Remove a opção de controle antes de repassar argumentos ao programa.
if [[ "${1:-}" == "--rebuild" ]]; then
    shift
fi

exec java -jar "$JAR" "$@"
