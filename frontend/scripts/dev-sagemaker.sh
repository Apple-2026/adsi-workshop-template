#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
FRONTEND_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"

# Kill previous instances
kill $(lsof -ti:3000 -ti:3001 2>/dev/null) 2>/dev/null || true
sleep 1

export SAGEMAKER=1

cd "$FRONTEND_DIR"

# Start Next.js on port 3001 (localhost only)
npx next dev -H 127.0.0.1 -p 3001 &
NEXT_PID=$!

# Wait for Next.js to be ready
echo "Waiting for Next.js on port 3001..."
for i in $(seq 1 30); do
  if curl -s -o /dev/null http://127.0.0.1:3001/codeeditor/default/absports/3000/ 2>/dev/null; then
    break
  fi
  sleep 1
done

# Start restore proxy on port 3000
node "$SCRIPT_DIR/sagemaker-proxy.mjs" &
PROXY_PID=$!

echo ""
echo "=== SageMaker Frontend Ready ==="
echo "  Next.js:  http://127.0.0.1:3001 (PID $NEXT_PID)"
echo "  Proxy:    http://0.0.0.0:3000   (PID $PROXY_PID)"
echo ""
echo "Open in browser: PORTS tab → port 3000 globe → replace 'ports' with 'absports'"
echo ""

# Wait for either process to exit
wait -n $NEXT_PID $PROXY_PID 2>/dev/null || true
kill $NEXT_PID $PROXY_PID 2>/dev/null || true
