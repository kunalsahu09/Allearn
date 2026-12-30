import React, { useEffect, useRef, useState } from "react";
import * as THREE from "three";
import {
  ChevronLeft,
  ChevronRight,
  Cpu,
  Eye,
  EyeOff,
  Pause,
  Play,
  RotateCcw,
  Volume2,
  ZoomIn,
  ZoomOut,
} from "lucide-react";
import { webSoundEngine } from "../services/soundService";

const SCENES = [
  {
    id: 1,
    titleEn: "Enter the Science Lab",
    badge: "BELL JAR EXPERIMENT LAB",
    highlight: "Glass Bell Jar • Electric Bell • Vacuum Pump • Pressure Gauge",
    observe: "Drag to orbit around the 3D Bell Jar, Electric Bell, Vacuum Pump, connecting hose & Pressure Gauge.",
    narrationHi:
      "आज हम जानेंगे कि Sound कैसे पैदा होती है और एक जगह से दूसरी जगह तक कैसे पहुँचती है। इसके लिए हम एक खास प्रयोग देखेंगे।",
    formula: null,
    cam: { x: 2.3, y: 1.9, z: 6.0, tx: 0.4, ty: 0.4 },
    reasonEn: "An electric bell is hung inside a sealed glass jar filled with air and connected to a vacuum pump.",
  },
  {
    id: 2,
    titleEn: "The Electric Bell Starts Buzzing",
    badge: "PRODUCTION OF SOUND",
    highlight: "Vibration → Sound",
    observe: "Watch the brass hammer strike the bell rapidly and sound wave rings expand outward.",
    narrationHi:
      "देखो, जब इलेक्ट्रिक बेल का हथौड़ा तेजी से बेल से टकराता है, तो बेल में कंपन पैदा होता है। इसी कंपन के कारण ध्वनि उत्पन्न होती है।",
    formula: "Vibration → Sound",
    cam: { x: 0.4, y: 0.85, z: 3.1, tx: -0.25, ty: 0.55 },
    reasonEn: "Sound is always produced by the rapid back-and-forth vibration of a source object.",
  },
  {
    id: 3,
    titleEn: "Show the Air Molecules",
    badge: "AIR MOLECULES OSCILLATE IN PLACE",
    highlight: "Red molecule oscillates back-and-forth — NEVER travels to the ear!",
    observe: "Follow the highlighted RED molecule — it only swings around its mean position while energy moves right.",
    narrationHi:
      "अब कैमरा हवा के अंदर जा रहा है। यहाँ छोटे-छोटे molecules मौजूद हैं। जब बेल कंपन करती है, तो पास के molecules भी आगे-पीछे हिलने लगते हैं।",
    formula: "Energy propagates, particles oscillate",
    cam: { x: 0.0, y: 0.45, z: 3.3, tx: 0.0, ty: 0.35 },
    reasonEn: "Particles pass vibrational energy to neighbours without leaving their mean positions.",
  },
  {
    id: 4,
    titleEn: "Compression",
    badge: "COMPRESSION (HIGH PRESSURE)",
    highlight: "Particles crowded together  →  C",
    observe: "Notice the golden crowded zone (C) where air molecules squeeze close together (high pressure).",
    narrationHi:
      "जब हवा के कण एक-दूसरे के पास आ जाते हैं, तो उस क्षेत्र को Compression कहते हैं। यहाँ pressure ज्यादा होता है।",
    formula: "Compression (C) = High Pressure",
    cam: { x: -0.65, y: 0.35, z: 2.55, tx: -0.45, ty: 0.3 },
    reasonEn: "High local density and pressure occur wherever oscillating particles crowd together.",
  },
  {
    id: 5,
    titleEn: "Rarefaction",
    badge: "RAREFACTION (LOW PRESSURE)",
    highlight: "Particles spread far apart  →  R",
    observe: "Notice the cool blue spread-out zone (R) where air molecules pull far apart (low pressure).",
    narrationHi:
      "जब हवा के कण एक-दूसरे से दूर हो जाते हैं, तो उस क्षेत्र को Rarefaction कहते हैं। यहाँ pressure कम होता है।",
    formula: "Rarefaction (R) = Low Pressure",
    cam: { x: 0.85, y: 0.35, z: 2.55, tx: 0.55, ty: 0.3 },
    reasonEn: "Low local density and pressure occur wherever oscillating particles move apart.",
  },
  {
    id: 6,
    titleEn: "Complete Longitudinal Wave",
    badge: "LONGITUDINAL WAVE",
    highlight: "Particle motion ∥ Wave direction",
    observe: "See alternating Compression (C) and Rarefaction (R) moving forward while molecules vibrate horizontally.",
    narrationHi:
      "ध्यान दो, हवा के कण आगे-पीछे कंपन कर रहे हैं, लेकिन ध्वनि की तरंग आगे बढ़ रही है। इसलिए Sound Wave को Longitudinal Wave कहते हैं।",
    formula: "Particle motion ∥ Wave direction",
    cam: { x: 0.0, y: 0.65, z: 4.5, tx: 0.0, ty: 0.25 },
    reasonEn: "Because particle oscillation is parallel to wave propagation, sound in air is a longitudinal wave.",
  },
  {
    id: 7,
    titleEn: "Bell Jar Vacuum Experiment",
    badge: "BELL JAR VACUUM EXPERIMENT",
    highlight: "Vacuum Pump removes air → Bell still vibrates, sound fades to 0%",
    observe: "Watch Pressure drop 1.0 → 0.0 atm, air spheres vanish, the bell STILL vibrates, and audible sound fades out!",
    narrationHi:
      "अब हम बेल जार से हवा निकाल रहे हैं। ध्यान से देखो, बेल अभी भी कंपन कर रही है, लेकिन बाहर सुनाई देने वाली आवाज धीरे-धीरे कम हो रही है। ऐसा इसलिए होता है क्योंकि ध्वनि को आगे बढ़ने के लिए माध्यम चाहिए।",
    formula: "Vacuum = No Medium → No Sound",
    cam: { x: 1.7, y: 1.45, z: 5.5, tx: 0.45, ty: 0.35 },
    reasonEn: "Sound is a mechanical wave and requires a material medium (solid, liquid, or gas) to travel.",
  },
  {
    id: 8,
    titleEn: "Final Recap",
    badge: "RECAP: HOW SOUND TRAVELS",
    highlight: "Vibrating Bell → Air Molecules → Compression & Rarefaction → Sound Wave",
    observe: "Trace the complete 4-step cause-and-effect chain one more time before quizzing yourself.",
    narrationHi:
      "तो आज हमने सीखा कि कंपन से ध्वनि पैदा होती है। ध्वनि माध्यम के कणों के कंपन के जरिए आगे बढ़ती है और Longitudinal Wave के रूप में यात्रा करती है।",
    formula: "Bell → Molecules → C & R → Wave",
    cam: { x: 0.0, y: 1.1, z: 5.1, tx: 0.0, ty: 0.35 },
    reasonEn: "Vibration creates alternating compressions and rarefactions that propagate as a longitudinal wave.",
  },
];

function speakHindi(text, onState) {
  if (typeof window === "undefined" || !("speechSynthesis" in window)) {
    onState?.("SpeechSynthesis unavailable in this browser.");
    return;
  }
  window.speechSynthesis.cancel();
  const utt = new SpeechSynthesisUtterance(text);
  utt.lang = "hi-IN";
  utt.rate = 0.94;
  const voices = window.speechSynthesis.getVoices();
  const hiVoice = voices.find((v) => v.lang?.toLowerCase().startsWith("hi"));
  if (hiVoice) utt.voice = hiVoice;
  utt.onstart = () => onState?.("Speaking Hindi narration...");
  utt.onend = () => onState?.("Narration finished");
  utt.onerror = () => onState?.("Tap Replay Voice if blocked by browser.");
  window.speechSynthesis.speak(utt);
}

export default function BellJar3DClassroom() {
  const [sceneIdx, setSceneIdx] = useState(0);
  const [isPlaying, setIsPlaying] = useState(true);
  const [slowMo, setSlowMo] = useState(false);
  const [closeUp, setCloseUp] = useState(false);
  const [showLabels, setShowLabels] = useState(true);
  const [lowPerf2D, setLowPerf2D] = useState(false);
  const [webglError, setWebglError] = useState("");
  const [soundStatus, setSoundStatus] = useState("");
  const [voiceStatus, setVoiceStatus] = useState("Tap Play Voice for Hindi narration");
  const [vacuumPct, setVacuumPct] = useState(0);
  const [replaySeed, setReplaySeed] = useState(0);

  const sceneRef = useRef(0);
  const playingRef = useRef(true);
  const slowRef = useRef(false);
  const closeRef = useRef(false);
  const vacRef = useRef(0);
  const mountRef = useRef(null);
  const canvas2dRef = useRef(null);
  const orbitRef = useRef({ yaw: 0, pitch: 0, dragging: false, lx: 0, ly: 0 });
  const strikeBucketRef = useRef(-1);

  sceneRef.current = sceneIdx;
  playingRef.current = isPlaying;
  slowRef.current = slowMo;
  closeRef.current = closeUp;

  const currentScene = SCENES[sceneIdx];

  // Reset vacuum progress on scene enter or replay
  useEffect(() => {
    vacRef.current = 0;
    setVacuumPct(0);
    strikeBucketRef.current = -1;
  }, [sceneIdx, replaySeed]);

  // Cancel TTS on unmount
  useEffect(() => {
    return () => {
      if (typeof window !== "undefined" && "speechSynthesis" in window) {
        window.speechSynthesis.cancel();
      }
    };
  }, []);

  // Real Three.js WebGL 3D Scene
  useEffect(() => {
    if (lowPerf2D || !mountRef.current) return undefined;
    const container = mountRef.current;
    let renderer;
    try {
      renderer = new THREE.WebGLRenderer({ antialias: true, alpha: false, powerPreference: "high-performance" });
    } catch (err) {
      setWebglError("WebGL unavailable on this device — switched to 2.5D Canvas fallback.");
      setLowPerf2D(true);
      return undefined;
    }

    const width = container.clientWidth || 720;
    const height = container.clientHeight || 420;
    renderer.setSize(width, height);
    renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
    renderer.shadowMap.enabled = true;
    renderer.setClearColor(0x061529);
    container.innerHTML = "";
    container.appendChild(renderer.domElement);

    const threeScene = new THREE.Scene();
    threeScene.fog = new THREE.Fog(0x061529, 7, 16);

    const camera = new THREE.PerspectiveCamera(45, width / height, 0.1, 40);
    camera.position.set(2.3, 1.9, 6.0);

    // Lighting
    const ambient = new THREE.AmbientLight(0xbde0fe, 0.85);
    threeScene.add(ambient);
    const keyLight = new THREE.DirectionalLight(0xffffff, 1.65);
    keyLight.position.set(4, 6, 5);
    keyLight.castShadow = true;
    threeScene.add(keyLight);
    const rimLight = new THREE.PointLight(0x38bdf8, 1.4, 12);
    rimLight.position.set(-3, 2, -2);
    threeScene.add(rimLight);

    // Lab Bench
    const benchGeo = new THREE.BoxGeometry(8.5, 0.32, 4.0);
    const benchMat = new THREE.MeshStandardMaterial({ color: 0x1e293b, roughness: 0.55, metalness: 0.2 });
    const bench = new THREE.Mesh(benchGeo, benchMat);
    bench.position.set(0.3, -0.82, 0);
    bench.receiveShadow = true;
    threeScene.add(bench);

    // Lab Apparatus Group (shown in scenes 0, 1, 6, 7)
    const labGroup = new THREE.Group();
    threeScene.add(labGroup);

    // Rubber Seal Base
    const basePlate = new THREE.Mesh(
      new THREE.CylinderGeometry(1.48, 1.56, 0.18, 48),
      new THREE.MeshStandardMaterial({ color: 0x0f172a, roughness: 0.65, metalness: 0.35 })
    );
    basePlate.position.set(-0.25, -0.58, 0);
    labGroup.add(basePlate);

    // Glass Bell Jar Dome (Cylinder + Hemisphere cap)
    const glassMat = new THREE.MeshPhysicalMaterial({
      color: 0xbde0fe,
      transparent: true,
      opacity: 0.22,
      roughness: 0.08,
      metalness: 0.05,
      transmission: 0.25,
      side: THREE.DoubleSide,
      depthWrite: false,
    });
    const jarWall = new THREE.Mesh(new THREE.CylinderGeometry(1.32, 1.32, 1.65, 48, 1, true), glassMat);
    jarWall.position.set(-0.25, 0.30, 0);
    labGroup.add(jarWall);

    const jarDome = new THREE.Mesh(new THREE.SphereGeometry(1.32, 48, 24, 0, Math.PI * 2, 0, Math.PI / 2), glassMat);
    jarDome.position.set(-0.25, 1.12, 0);
    labGroup.add(jarDome);

    const jarKnob = new THREE.Mesh(
      new THREE.SphereGeometry(0.18, 24, 24),
      new THREE.MeshPhysicalMaterial({ color: 0xe0f2fe, transparent: true, opacity: 0.55, roughness: 0.1 })
    );
    jarKnob.position.set(-0.25, 2.48, 0);
    labGroup.add(jarKnob);

    // Wires
    const wireMatRed = new THREE.MeshStandardMaterial({ color: 0xef4444 });
    const wireMatDark = new THREE.MeshStandardMaterial({ color: 0x334155 });
    const w1 = new THREE.Mesh(new THREE.CylinderGeometry(0.025, 0.025, 1.4, 8), wireMatRed);
    w1.position.set(-0.35, 1.55, 0);
    labGroup.add(w1);
    const w2 = new THREE.Mesh(new THREE.CylinderGeometry(0.025, 0.025, 1.4, 8), wireMatDark);
    w2.position.set(-0.15, 1.55, 0);
    labGroup.add(w2);

    // Electric Brass Bell Gong
    const bellGroup = new THREE.Group();
    bellGroup.position.set(-0.25, 0.52, 0);
    labGroup.add(bellGroup);

    const bellGong = new THREE.Mesh(
      new THREE.SphereGeometry(0.46, 32, 24),
      new THREE.MeshStandardMaterial({ color: 0xf59e0b, metalness: 0.85, roughness: 0.22 })
    );
    bellGong.scale.set(1, 0.72, 0.58);
    bellGroup.add(bellGong);

    const bellBolt = new THREE.Mesh(
      new THREE.CylinderGeometry(0.08, 0.08, 0.62, 16),
      new THREE.MeshStandardMaterial({ color: 0x78350f, metalness: 0.7, roughness: 0.3 })
    );
    bellBolt.rotation.x = Math.PI / 2;
    bellGroup.add(bellBolt);

    // Electromagnet Hammer Arm
    const hammerPivot = new THREE.Group();
    hammerPivot.position.set(0.55, 0.30, 0);
    bellGroup.add(hammerPivot);
    const arm = new THREE.Mesh(
      new THREE.BoxGeometry(0.06, 0.62, 0.06),
      new THREE.MeshStandardMaterial({ color: 0xcbd5e1, metalness: 0.8, roughness: 0.2 })
    );
    arm.position.set(0, -0.3, 0);
    hammerPivot.add(arm);
    const head = new THREE.Mesh(
      new THREE.SphereGeometry(0.11, 20, 20),
      new THREE.MeshStandardMaterial({ color: 0xfde047, metalness: 0.85, roughness: 0.2 })
    );
    head.position.set(0, -0.60, 0);
    hammerPivot.add(head);

    // Expanding Sound Rings inside Jar
    const rings = [];
    for (let i = 0; i < 3; i++) {
      const rMesh = new THREE.Mesh(
        new THREE.TorusGeometry(0.55, 0.025, 12, 48),
        new THREE.MeshBasicMaterial({ color: 0x38bdf8, transparent: true, opacity: 0.65 })
      );
      rMesh.position.set(-0.25, 0.52, 0);
      labGroup.add(rMesh);
      rings.push(rMesh);
    }

    // Air Molecules inside Jar (for Vacuum fade)
    const jarAirSpheres = [];
    const airGeo = new THREE.SphereGeometry(0.048, 12, 12);
    for (let i = 0; i < 42; i++) {
      const mat = new THREE.MeshStandardMaterial({ color: 0x7dd3fc, roughness: 0.2 });
      const m = new THREE.Mesh(airGeo, mat);
      const angle = (i * 2.3999) % (Math.PI * 2);
      const rad = 0.55 + ((i * 7) % 10) * 0.06;
      const y = -0.30 + ((i * 11) % 12) * 0.14;
      m.userData = { bx: -0.25 + Math.cos(angle) * rad, by: y, bz: Math.sin(angle) * rad * 0.85, phase: i * 0.7 };
      m.position.set(m.userData.bx, m.userData.by, m.userData.bz);
      labGroup.add(m);
      jarAirSpheres.push(m);
    }

    // Curved Vacuum Connecting Hose
    const curve = new THREE.CatmullRomCurve3([
      new THREE.Vector3(1.15, -0.52, 0),
      new THREE.Vector3(1.55, -0.46, 0.18),
      new THREE.Vector3(1.88, -0.20, 0.08),
      new THREE.Vector3(2.15, -0.18, 0),
    ]);
    const hose = new THREE.Mesh(
      new THREE.TubeGeometry(curve, 24, 0.065, 12, false),
      new THREE.MeshStandardMaterial({ color: 0x38bdf8, roughness: 0.4, metalness: 0.2 })
    );
    labGroup.add(hose);

    // Vacuum Pump Box
    const pumpBox = new THREE.Mesh(
      new THREE.BoxGeometry(0.95, 0.78, 0.82),
      new THREE.MeshStandardMaterial({ color: 0x1e3a5f, metalness: 0.5, roughness: 0.35 })
    );
    pumpBox.position.set(2.58, -0.26, 0);
    labGroup.add(pumpBox);

    // Pressure Gauge Dial + Needle
    const gaugeBody = new THREE.Mesh(
      new THREE.CylinderGeometry(0.32, 0.32, 0.14, 32),
      new THREE.MeshStandardMaterial({ color: 0xf8fafc, metalness: 0.2, roughness: 0.35 })
    );
    gaugeBody.rotation.x = Math.PI / 2;
    gaugeBody.position.set(2.58, 0.52, 0.08);
    labGroup.add(gaugeBody);

    const gaugeRim = new THREE.Mesh(
      new THREE.TorusGeometry(0.32, 0.04, 12, 32),
      new THREE.MeshStandardMaterial({ color: 0x38bdf8, metalness: 0.7, roughness: 0.25 })
    );
    gaugeRim.position.set(2.58, 0.52, 0.14);
    labGroup.add(gaugeRim);

    const needleGroup = new THREE.Group();
    needleGroup.position.set(2.58, 0.52, 0.18);
    const needle = new THREE.Mesh(
      new THREE.BoxGeometry(0.035, 0.24, 0.02),
      new THREE.MeshBasicMaterial({ color: 0xef4444 })
    );
    needle.position.y = 0.1;
    needleGroup.add(needle);
    labGroup.add(needleGroup);

    // Microscopic Longitudinal Wave Group (shown in scenes 2, 3, 4, 5)
    const microGroup = new THREE.Group();
    threeScene.add(microGroup);
    const microSpheres = [];
    const microCols = 22;
    const microRows = 4;
    const mGeo = new THREE.SphereGeometry(0.068, 14, 14);
    for (let r = 0; r < microRows; r++) {
      for (let c = 0; c < microCols; c++) {
        const isTracked = r === 1 && c === Math.floor(microCols / 2);
        const mat = new THREE.MeshStandardMaterial({
          color: isTracked ? 0xef4444 : 0x7dd3fc,
          roughness: 0.25,
          metalness: 0.15,
        });
        const sp = new THREE.Mesh(mGeo, mat);
        const x0 = -2.4 + (c / (microCols - 1)) * 4.8;
        const y0 = -0.35 + (r / (microRows - 1)) * 1.25;
        const z0 = ((c * 5 + r * 7) % 5 - 2) * 0.14;
        sp.scale.setScalar(isTracked ? 1.45 : 1.0);
        sp.userData = { x0, y0, z0, isTracked };
        sp.position.set(x0, y0, z0);
        microGroup.add(sp);
        microSpheres.push(sp);
      }
    }

    // Green Wave Propagation Arrow in Microscopic View
    const propArrow = new THREE.ArrowHelper(
      new THREE.Vector3(1, 0, 0),
      new THREE.Vector3(-2.1, 1.25, 0),
      4.2,
      0x34d399,
      0.34,
      0.22
    );
    microGroup.add(propArrow);

    const onPointerDown = (e) => {
      orbitRef.current.dragging = true;
      orbitRef.current.lx = e.clientX;
      orbitRef.current.ly = e.clientY;
    };
    const onPointerMove = (e) => {
      if (!orbitRef.current.dragging) return;
      orbitRef.current.yaw = Math.max(-1.0, Math.min(1.0, orbitRef.current.yaw + (e.clientX - orbitRef.current.lx) * 0.008));
      orbitRef.current.pitch = Math.max(-0.45, Math.min(0.65, orbitRef.current.pitch + (e.clientY - orbitRef.current.ly) * 0.006));
      orbitRef.current.lx = e.clientX;
      orbitRef.current.ly = e.clientY;
    };
    const onPointerUp = () => {
      orbitRef.current.dragging = false;
    };

    const dom = renderer.domElement;
    dom.style.cursor = "grab";
    dom.addEventListener("pointerdown", onPointerDown);
    window.addEventListener("pointermove", onPointerMove);
    window.addEventListener("pointerup", onPointerUp);

    const handleResize = () => {
      if (!container) return;
      const w = container.clientWidth || 720;
      const h = container.clientHeight || 420;
      renderer.setSize(w, h);
      camera.aspect = w / h;
      camera.updateProjectionMatrix();
    };
    window.addEventListener("resize", handleResize);

    let rafId = 0;
    let simTime = 0;
    let lastTs = performance.now();
    const lookTarget = new THREE.Vector3(0.4, 0.4, 0);

    const tick = (now) => {
      rafId = requestAnimationFrame(tick);
      const dt = Math.min(0.05, (now - lastTs) / 1000);
      lastTs = now;
      const speedMult = slowRef.current ? 0.35 : 1.0;
      if (playingRef.current) {
        simTime += dt * speedMult;
      }

      const sc = sceneRef.current;
      const isMicro = sc >= 2 && sc <= 5;
      labGroup.visible = !isMicro;
      microGroup.visible = isMicro;

      // Scene 7 vacuum ramp (0 -> 1 over ~9s)
      if (sc === 6 && playingRef.current) {
        vacRef.current = Math.min(1, vacRef.current + dt * 0.11 * speedMult);
        setVacuumPct(Math.round(vacRef.current * 100));
      } else if (sc !== 6) {
        vacRef.current = 0;
      }
      const airDensity = sc === 6 ? Math.max(0, 1 - vacRef.current) : 1;

      // Synchronized Electric Bell + Vacuum Pump SFX
      if (playingRef.current && (sc === 1 || sc === 2 || sc === 5 || sc === 6 || sc === 7)) {
        const strike = Math.floor(simTime * 1.9);
        if (strike !== strikeBucketRef.current) {
          strikeBucketRef.current = strike;
          if (sc === 1) webSoundEngine.play("ELECTRIC_BELL", 200, 0.85);
          else if (sc === 6) {
            if (vacRef.current > 0.1 && vacRef.current < 0.9 && strike % 2 === 1) {
              webSoundEngine.play("VACUUM_PUMP", 250, 0.55);
            }
            if (airDensity > 0.08) webSoundEngine.play("ELECTRIC_BELL", 200, airDensity * 0.9);
          } else if (strike % 2 === 0) {
            webSoundEngine.play("ELECTRIC_BELL", 200, 0.45);
          }
        }
      }

      // Bell vibration (ALWAYS vibrates in Scene 7 even at vacuum!)
      const bellOn = sc !== 0 || simTime > 1.2;
      bellGong.position.x = bellOn ? Math.sin(simTime * 48) * 0.025 : 0;
      hammerPivot.rotation.z = bellOn ? Math.sin(simTime * 28) * 0.35 : 0.1;

      // Rings fade out with airDensity
      rings.forEach((ring, i) => {
        const rp = (simTime * 0.85 + i * 0.33) % 1;
        ring.scale.setScalar(1 + rp * 1.5);
        ring.material.opacity = bellOn ? (1 - rp) * airDensity * 0.72 : 0;
      });

      // Jar Air molecules vanish smoothly during vacuum
      jarAirSpheres.forEach((m, i) => {
        const keep = i < Math.floor(jarAirSpheres.length * airDensity);
        m.visible = keep;
        if (keep) {
          const d = Math.sin(simTime * 7 - m.userData.phase) * 0.045;
          m.position.x = m.userData.bx + d;
          m.position.y = m.userData.by + Math.cos(simTime * 5 + m.userData.phase) * 0.02;
        }
      });

      // Pressure gauge needle rotates 1.0 -> 0.0 atm
      needleGroup.rotation.z = -1.6 + (1 - airDensity) * 3.2;

      // Pump subtle vibration during vacuuming
      pumpBox.position.x = sc === 6 && vacRef.current > 0.05 && vacRef.current < 0.96 ? 2.58 + Math.sin(simTime * 50) * 0.015 : 2.58;

      // Microscopic longitudinal wave: dx = A sin(k x0 - omega) => compression where -cos == +1
      if (isMicro) {
        const k = 2.6;
        const omega = simTime * 4.2;
        microSpheres.forEach((sp) => {
          const phase = k * sp.userData.x0 - omega;
          const dx = Math.sin(phase) * 0.17;
          const density = -Math.cos(phase);
          sp.position.x = sp.userData.x0 + dx;
          if (!sp.userData.isTracked) {
            if (density > 0.45) sp.material.color.setHex(0xfbbf24);
            else if (density < -0.45) sp.material.color.setHex(0x38bdf8);
            else sp.material.color.setHex(0xbae6fd);
          }
        });
      }

      // Smooth Camera Dolly + Orbit offset
      const cfg = SCENES[sc].cam;
      const zoomFactor = closeRef.current ? 0.78 : 1.0;
      const targetPos = new THREE.Vector3(
        cfg.x + Math.sin(orbitRef.current.yaw) * 2.4,
        cfg.y + orbitRef.current.pitch * 1.8,
        cfg.z * zoomFactor
      );
      camera.position.lerp(targetPos, 0.08);
      lookTarget.lerp(new THREE.Vector3(cfg.tx, cfg.ty, 0), 0.08);
      camera.lookAt(lookTarget);

      renderer.render(threeScene, camera);
    };

    rafId = requestAnimationFrame(tick);

    return () => {
      cancelAnimationFrame(rafId);
      dom.removeEventListener("pointerdown", onPointerDown);
      window.removeEventListener("pointermove", onPointerMove);
      window.removeEventListener("pointerup", onPointerUp);
      window.removeEventListener("resize", handleResize);
      renderer.dispose();
    };
  }, [lowPerf2D]);

  // Low-Performance 2.5D HTML5 Canvas Fallback
  useEffect(() => {
    if (!lowPerf2D || !canvas2dRef.current) return undefined;
    const canvas = canvas2dRef.current;
    const ctx = canvas.getContext("2d");
    let raf = 0;
    let t = 0;
    let last = performance.now();

    const draw = (now) => {
      raf = requestAnimationFrame(draw);
      const dt = Math.min(0.05, (now - last) / 1000);
      last = now;
      if (playingRef.current) t += dt * (slowRef.current ? 0.35 : 1);
      const w = canvas.width;
      const h = canvas.height;
      ctx.fillStyle = "#061529";
      ctx.fillRect(0, 0, w, h);

      const sc = sceneRef.current;
      if (sc >= 2 && sc <= 5) {
        const k = (Math.PI * 4) / (w * 0.8);
        for (let r = 0; r < 4; r++) {
          const y = h * 0.28 + r * (h * 0.14);
          for (let c = 0; c < 18; c++) {
            const x0 = w * 0.1 + (c / 17) * (w * 0.8);
            const phase = k * (x0 - w * 0.1) - t * 3.8;
            const x = x0 + Math.sin(phase) * 14;
            const dens = -Math.cos(phase);
            ctx.beginPath();
            ctx.fillStyle = r === 1 && c === 9 ? "#ef4444" : dens > 0.45 ? "#fbbf24" : "#7dd3fc";
            ctx.arc(x, y, r === 1 && c === 9 ? 8 : 5, 0, Math.PI * 2);
            ctx.fill();
          }
        }
      } else {
        const air = sc === 6 ? Math.max(0, 1 - vacRef.current) : 1;
        if (sc === 6 && playingRef.current) {
          vacRef.current = Math.min(1, vacRef.current + dt * 0.11);
          setVacuumPct(Math.round(vacRef.current * 100));
        }
        ctx.strokeStyle = "#bae6fd";
        ctx.lineWidth = 3;
        ctx.strokeRect(w * 0.32, h * 0.18, w * 0.36, h * 0.62);
        const jitter = Math.sin(t * 40) * 4;
        ctx.beginPath();
        ctx.fillStyle = "#f59e0b";
        ctx.arc(w * 0.5 + jitter, h * 0.5, 34, 0, Math.PI * 2);
        ctx.fill();
        for (let i = 0; i < Math.floor(20 * air); i++) {
          ctx.beginPath();
          ctx.fillStyle = "#7dd3fc";
          ctx.arc(w * 0.35 + ((i * 37) % 180), h * 0.25 + ((i * 29) % 140), 4, 0, Math.PI * 2);
          ctx.fill();
        }
      }
    };
    raf = requestAnimationFrame(draw);
    return () => cancelAnimationFrame(raf);
  }, [lowPerf2D]);

  const handleTestSound = () => {
    const res = webSoundEngine.testSound();
    const diag = webSoundEngine.getDiagnostics();
    setSoundStatus(`${res.message} • vol ${diag.volumePct}%`);
  };

  return (
    <div className="card-stack" data-testid="bell-jar-3d-classroom">
      <div className="card" style={{ padding: 14 }}>
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", gap: 8, flexWrap: "wrap", marginBottom: 8 }}>
          <div>
            <div style={{ fontSize: "0.72rem", fontWeight: 700, color: "var(--primary)", letterSpacing: "0.04em" }}>
              {lowPerf2D ? "2.5D CANVAS FALLBACK" : "REAL 3D WEBGL (THREE.JS)"} • SCENE {sceneIdx + 1} / {SCENES.length}
            </div>
            <h2 style={{ margin: "2px 0 0", fontSize: "1.18rem" }}>
              {sceneIdx + 1}. {currentScene.titleEn}
            </h2>
          </div>
          <div style={{ display: "flex", gap: 6, flexWrap: "wrap" }}>
            <button
              type="button"
              className="chip"
              onClick={() => setLowPerf2D((v) => !v)}
              data-testid="toggle-3d-fallback"
            >
              <Cpu size={14} /> {lowPerf2D ? "Switch to 3D WebGL" : "Low-Perf 2.5D"}
            </button>
            <button type="button" className="chip" onClick={() => setShowLabels((v) => !v)}>
              {showLabels ? <Eye size={14} /> : <EyeOff size={14} />} Labels
            </button>
          </div>
        </div>

        {webglError && (
          <div className="notice warn" style={{ marginBottom: 8, fontSize: "0.82rem" }}>
            {webglError}
          </div>
        )}

        {/* Viewport */}
        <div
          style={{
            position: "relative",
            width: "100%",
            height: 410,
            borderRadius: 16,
            overflow: "hidden",
            background: "#061529",
          }}
        >
          {lowPerf2D ? (
            <canvas ref={canvas2dRef} width={720} height={410} style={{ width: "100%", height: "100%", display: "block" }} />
          ) : (
            <div ref={mountRef} style={{ width: "100%", height: "100%" }} />
          )}

          {showLabels && (
            <div
              style={{
                position: "absolute",
                top: 12,
                left: "50%",
                transform: "translateX(-50%)",
                background: "rgba(6,21,41,0.78)",
                color: "#fde68a",
                padding: "5px 14px",
                borderRadius: 999,
                fontSize: "0.78rem",
                fontWeight: 700,
                textAlign: "center",
                pointerEvents: "none",
                whiteSpace: "nowrap",
              }}
            >
              {currentScene.badge}
            </div>
          )}

          {showLabels && (
            <div
              style={{
                position: "absolute",
                bottom: 10,
                left: 12,
                right: 12,
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
                gap: 8,
                pointerEvents: "none",
              }}
            >
              <span
                style={{
                  background: "rgba(6,21,41,0.82)",
                  color: "#e0f2fe",
                  padding: "4px 10px",
                  borderRadius: 8,
                  fontSize: "0.76rem",
                }}
              >
                {currentScene.highlight}
              </span>
              {sceneIdx === 6 && (
                <span
                  style={{
                    background: vacuumPct > 65 ? "#7f1d1d" : "#065f46",
                    color: "#fff",
                    padding: "4px 10px",
                    borderRadius: 8,
                    fontSize: "0.76rem",
                    fontWeight: 700,
                  }}
                >
                  Pressure: {(1 - vacuumPct / 100).toFixed(2)} atm • Sound: {Math.max(0, 100 - vacuumPct)}%
                </span>
              )}
            </div>
          )}
        </div>

        {/* Pause & Observe prompt */}
        <div
          style={{
            marginTop: 10,
            padding: "8px 12px",
            borderRadius: 12,
            background: "rgba(56,189,248,0.12)",
            fontSize: "0.84rem",
          }}
        >
          <strong>OBSERVE:</strong> {currentScene.observe}
        </div>

        {/* Playback Controls */}
        <div style={{ display: "flex", gap: 8, flexWrap: "wrap", marginTop: 10 }}>
          <button
            type="button"
            className="chip"
            disabled={sceneIdx === 0}
            onClick={() => setSceneIdx((i) => Math.max(0, i - 1))}
            data-testid="classroom-prev-scene"
          >
            <ChevronLeft size={16} /> Prev
          </button>
          <button
            type="button"
            className="btn-primary"
            onClick={() => setIsPlaying((p) => !p)}
            data-testid="classroom-play-pause"
          >
            {isPlaying ? <Pause size={16} /> : <Play size={16} />} {isPlaying ? "Pause" : "Play"}
          </button>
          <button
            type="button"
            className="chip"
            onClick={() => {
              setReplaySeed((s) => s + 1);
              setIsPlaying(true);
            }}
          >
            <RotateCcw size={15} /> Replay Scene
          </button>
          <button
            type="button"
            className="chip"
            disabled={sceneIdx === SCENES.length - 1}
            onClick={() => setSceneIdx((i) => Math.min(SCENES.length - 1, i + 1))}
            data-testid="classroom-next-scene"
          >
            Next <ChevronRight size={16} />
          </button>
          <button type="button" className={`chip ${slowMo ? "active" : ""}`} onClick={() => setSlowMo((s) => !s)}>
            {slowMo ? "0.35× Slow" : "1.0× Normal"}
          </button>
          <button type="button" className={`chip ${closeUp ? "active" : ""}`} onClick={() => setCloseUp((z) => !z)}>
            {closeUp ? <ZoomOut size={15} /> : <ZoomIn size={15} />} {closeUp ? "Wide" : "Close-up"}
          </button>
          <button type="button" className="chip" onClick={() => { orbitRef.current.yaw = 0; orbitRef.current.pitch = 0; }}>
            Reset Orbit
          </button>
        </div>

        {/* Scene Selector Pills */}
        <div style={{ display: "flex", gap: 6, flexWrap: "wrap", marginTop: 10 }}>
          {SCENES.map((s, idx) => (
            <button
              key={s.id}
              type="button"
              className={`chip ${idx === sceneIdx ? "active" : ""}`}
              onClick={() => setSceneIdx(idx)}
            >
              {idx + 1}. {s.titleEn}
            </button>
          ))}
        </div>
      </div>

      {/* Hindi Teacher Explanation & Audio Diagnostics Card */}
      <div className="card" style={{ padding: 16 }}>
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", gap: 8, flexWrap: "wrap" }}>
          <h3 style={{ margin: 0, fontSize: "1.02rem" }}>Hindi Teacher Narration & Scientific Reason</h3>
          <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
            <button
              type="button"
              className="btn-primary"
              onClick={() => speakHindi(currentScene.narrationHi, setVoiceStatus)}
              data-testid="classroom-play-narration"
            >
              <Play size={15} /> Play Voice
            </button>
            <button type="button" className="chip" onClick={handleTestSound} data-testid="classroom-test-sound">
              <Volume2 size={15} /> Test Sound Effect
            </button>
          </div>
        </div>

        <p style={{ fontSize: "1.05rem", lineHeight: 1.65, margin: "10px 0 8px" }}>{currentScene.narrationHi}</p>
        <p style={{ fontSize: "0.88rem", opacity: 0.85, margin: "0 0 6px" }}>
          <strong>Scientific Reason:</strong> {currentScene.reasonEn}
        </p>
        {currentScene.formula && (
          <div style={{ fontFamily: "monospace", fontWeight: 700, color: "var(--primary)", fontSize: "0.95rem" }}>
            Formula: {currentScene.formula}
          </div>
        )}
        <div style={{ marginTop: 10, fontSize: "0.78rem", opacity: 0.82 }}>
          <div>Voice: {voiceStatus}</div>
          <div>Audio Diagnostics: {soundStatus || "Tap Test Sound Effect to verify Web Audio electric bell output."}</div>
        </div>
      </div>
    </div>
  );
}
