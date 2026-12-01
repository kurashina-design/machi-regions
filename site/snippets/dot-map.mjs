import { listMunicipalities, listPrefectures } from "@kurashina-design/machi-regions";

const points = listPrefectures().items
  .flatMap((p) => listMunicipalities(p.code, { excludeDesignatedCities: true }).items)
  .filter((m) => m.latitude !== null && m.longitude !== null);

// A simple equirectangular projection is enough for an overview.
const circles = points.map((m) => {
  const x = ((m.longitude - 122) * 20).toFixed(1);
  const y = ((46 - m.latitude) * 24).toFixed(1);
  return `<circle cx="${x}" cy="${y}" r="1.5"><title>${m.name}</title></circle>`;
});
const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 520 560">${circles.join("")}</svg>`;

console.log(points.length);
console.log(circles[0]);
