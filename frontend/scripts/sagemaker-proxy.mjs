import http from "node:http";

const RESTORE_PREFIX = "/codeeditor/default";
const NEXT_PORT = 3001;
const LISTEN_PORT = 3000;

const server = http.createServer((req, res) => {
  const url = RESTORE_PREFIX + req.url;
  const proxyReq = http.request(
    { hostname: "127.0.0.1", port: NEXT_PORT, path: url, method: req.method, headers: req.headers },
    (proxyRes) => {
      res.writeHead(proxyRes.statusCode, proxyRes.headers);
      proxyRes.pipe(res, { end: true });
    }
  );
  proxyReq.on("error", (err) => {
    console.error("proxy error:", err.message);
    res.writeHead(502);
    res.end("Bad Gateway");
  });
  req.pipe(proxyReq, { end: true });
});

server.listen(LISTEN_PORT, "0.0.0.0", () => {
  console.log(`SageMaker proxy :${LISTEN_PORT} -> next :${NEXT_PORT} (prefix: ${RESTORE_PREFIX})`);
});
