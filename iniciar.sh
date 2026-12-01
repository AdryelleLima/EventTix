#!/usr/bin/env bash
# Compila o projeto e sobe o servidor EventTix (Tomcat embutido) em http://localhost:8080
cd "$(dirname "$0")" || exit 1
CP="EventTix Codigo/recursos/tomcat/*:EventTix Codigo/recursos/libs/*:EventTix Codigo/db/*"
rm -rf out && mkdir out
find "EventTix Codigo" -name "*.java" | sed 's/.*/"&"/' > out/fontes.txt
javac -encoding UTF-8 -d out -cp "$CP" @out/fontes.txt || exit 1
exec java -cp "out:$CP" servidor.ServidorEventTix
