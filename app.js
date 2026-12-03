
// KavehHUD - Animated Visual Prototype 0.2
// DEMO DATA ONLY

const $ = id => document.getElementById(id);

const points = Array(30).fill(25);

let current = {
  fps: 120,
  cpu: 54,
  gpu: 69,
  ram: 4.3
};

let target = { ...current };
let lastUpdate = 0;

function setGauge(id, value) {
  const element = $(id);
  if (element) {
    element.parentElement.style.setProperty(
      "--progress",
      `${Math.max(0, Math.min(100, value))}%`
    );
  }
}

function updateTargets() {
  target.fps = 90 + Math.random() * 60;
  target.cpu = 30 + Math.random() * 55;
  target.gpu = 25 + Math.random() * 70;
  target.ram = 3.2 + Math.random() * 1.6;
}

function animate(time) {
  if (time - lastUpdate > 1200) {
    updateTargets();
    lastUpdate = time;
  }

  const smooth = 0.075;

  for (const key of Object.keys(current)) {
    current[key] += (target[key] - current[key]) * smooth;
  }

  const fps = Math.round(current.fps);
  const cpu = Math.round(current.cpu);
  const gpu = Math.round(current.gpu);

  $("fps").textContent = fps;
  $("frameTime").textContent =
    (1000 / fps).toFixed(1) + " ms";

  $("cpuUsage").textContent = cpu + "%";
  $("gpuUsage").textContent = gpu + "%";
  $("ram").textContent = current.ram.toFixed(1) + " GB";

  setGauge("cpuUsageGauge", cpu);
  setGauge("gpuUsageGauge", gpu);
  setGauge("ramGauge", current.ram / 6 * 100);

  points.push(
    25 + (120 - current.fps) * 0.45
  );
  points.shift();

  const path = points.map((point, index) => {
    const x = index * (300 / (points.length - 1));
    return `${index === 0 ? "M" : "L"}${x.toFixed(1)} ${point.toFixed(1)}`;
  }).join(" ");

  $("chartLine").setAttribute("d", path);

  requestAnimationFrame(animate);
}

requestAnimationFrame(animate);