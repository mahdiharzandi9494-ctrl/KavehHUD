
const $ = id => document.getElementById(id);

const data = {
  fps: 120,
  frame: 8.3,
  ram: 1.2,
  ramMax: 2,
  entities: 24,
  chunks: 196,
  chunkMax: 256,
  ping: 42
};

const graph = Array.from({ length: 32 }, () => 20 + Math.random() * 12);

function vary(value, amount, min, max) {
  return Math.max(min, Math.min(max,
    value + (Math.random() - .5) * amount
  ));
}

function drawFPSGraph() {
  const width = 220;
  const height = 36;

  const points = graph.map((value, index) => {
    const x = index * width / (graph.length - 1);
    const y = height - (value / 40) * height;
    return `${x.toFixed(1)},${y.toFixed(1)}`;
  });

  $("fps-line").setAttribute("d", "M " + points.join(" L "));
  $("fps-area").setAttribute(
    "d",
    "M 0,36 L " + points.join(" L ") + " L 220,36 Z"
  );
}

function update() {
  // Preview-only simulated values
  data.fps = Math.round(vary(data.fps, 12, 45, 165));
  data.frame = vary(data.frame, 2.5, 4, 22);
  data.ram = vary(data.ram, .14, .4, data.ramMax);
  data.entities = Math.round(vary(data.entities, 9, 2, 70));
  data.chunks = Math.round(vary(data.chunks, 18, 60, data.chunkMax));
  data.ping = Math.round(vary(data.ping, 20, 12, 180));

  const ramPercent = Math.round(data.ram / data.ramMax * 100);
  const chunkPercent = Math.round(data.chunks / data.chunkMax * 100);

  $("fps").textContent = data.fps;
  $("frame").textContent = data.frame.toFixed(1);

  $("ram").textContent = data.ram.toFixed(1);
  $("ram-percent").textContent = ramPercent + "%";
  $("ram-ring").style.setProperty("--progress", ramPercent + "%");

  $("entities").textContent = data.entities;

  $("chunks").textContent = data.chunks;
  $("chunk-percent").textContent = chunkPercent + "%";
  $("chunk-ring").style.setProperty("--progress", chunkPercent + "%");

  $("ping").textContent = data.ping;

  $("fps-state").textContent =
    data.fps >= 90 ? "EXCELLENT" :
    data.fps >= 50 ? "STABLE" : "LOW";

  const pingState = $("ping-state");

  if (data.ping < 60) {
    pingState.textContent = "EXCELLENT";
    pingState.style.color = "#39e6a0";
  } else if (data.ping < 110) {
    pingState.textContent = "NORMAL";
    pingState.style.color = "#ffbd62";
  } else {
    pingState.textContent = "HIGH";
    pingState.style.color = "#ff7777";
  }

  graph.push(20 + Math.random() * 15);
  graph.shift();
  drawFPSGraph();
}

drawFPSGraph();
update();
setInterval(update, 800);