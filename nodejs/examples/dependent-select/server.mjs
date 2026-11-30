import { readFile } from "node:fs/promises";
import { createServer } from "node:http";
import { getMunicipality, listMunicipalities, listPrefectures } from "@kurashina-design/machi-regions";

const page = await readFile(new URL("./index.html", import.meta.url));

function respondJson(response, status, data) {
  response.writeHead(status, { "Content-Type": "application/json; charset=utf-8" });
  response.end(JSON.stringify(data));
}

const server = createServer((request, response) => {
  if (request.method !== "GET") {
    response.writeHead(405, { Allow: "GET" }).end();
    return;
  }

  const { pathname, searchParams } = new URL(request.url, "http://localhost");
  switch (pathname) {
    case "/":
      response.writeHead(200, { "Content-Type": "text/html; charset=utf-8" });
      response.end(page);
      break;
    case "/api/prefectures":
      respondJson(response, 200, listPrefectures());
      break;
    case "/api/municipalities":
      respondJson(response, 200, listMunicipalities(searchParams.get("prefecture") ?? ""));
      break;
    case "/api/validate": {
      const prefectureCode = searchParams.get("prefecture");
      const municipality = getMunicipality(searchParams.get("municipality") ?? "");
      const valid = municipality !== null && municipality.item.prefectureCode === prefectureCode;
      respondJson(response, valid ? 200 : 400, { valid });
      break;
    }
    default:
      response.writeHead(404).end();
  }
});

server.listen(Number(process.env.PORT ?? 3000), "127.0.0.1", () => {
  console.log(`http://127.0.0.1:${server.address().port}`);
});
