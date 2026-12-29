@echo off
cd /d "%~dp0.."
docker compose up -d kafka kafka-init kafka-ui
