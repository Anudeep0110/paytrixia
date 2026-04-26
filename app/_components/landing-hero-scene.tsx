"use client";

import { Float, Stars } from "@react-three/drei";
import { Canvas, useFrame } from "@react-three/fiber";
import { useRef } from "react";
import type { Group, Mesh } from "three";

function AnimatedMeshes() {
  const knotRef = useRef<Mesh>(null);
  const ringRef = useRef<Mesh>(null);
  const wireSphereRef = useRef<Mesh>(null);
  const shellRef = useRef<Group>(null);
  const orbitARef = useRef<Mesh>(null);
  const orbitBRef = useRef<Mesh>(null);
  const orbitCRef = useRef<Mesh>(null);

  useFrame((state, delta) => {
    const t = state.clock.elapsedTime;
    if (knotRef.current) {
      knotRef.current.rotation.x += delta * 0.35;
      knotRef.current.rotation.y += delta * 0.5;
    }
    if (ringRef.current) {
      ringRef.current.rotation.z -= delta * 0.28;
      ringRef.current.rotation.y += delta * 0.18;
    }
    if (wireSphereRef.current) {
      wireSphereRef.current.rotation.x -= delta * 0.2;
      wireSphereRef.current.rotation.y += delta * 0.15;
    }
    if (shellRef.current) {
      shellRef.current.rotation.y += delta * 0.08;
      shellRef.current.rotation.x = state.pointer.y * 0.12;
      shellRef.current.rotation.z = state.pointer.x * 0.12;
    }
    if (orbitARef.current) {
      orbitARef.current.position.x = Math.cos(t * 0.8) * 2.9;
      orbitARef.current.position.z = Math.sin(t * 0.8) * 1.9;
      orbitARef.current.position.y = Math.sin(t * 1.2) * 0.6;
    }
    if (orbitBRef.current) {
      orbitBRef.current.position.x = Math.cos(t * 1.1 + 1.8) * 2.4;
      orbitBRef.current.position.z = Math.sin(t * 1.1 + 1.8) * 2.2;
      orbitBRef.current.position.y = Math.sin(t * 1.4 + 0.7) * 0.55;
    }
    if (orbitCRef.current) {
      orbitCRef.current.position.x = Math.cos(t * 0.95 + 3.2) * 2.1;
      orbitCRef.current.position.z = Math.sin(t * 0.95 + 3.2) * 1.6;
      orbitCRef.current.position.y = Math.sin(t * 1.05 + 1.4) * 0.75;
    }
  });

  return (
    <group ref={shellRef}>
      <Float speed={1.5} rotationIntensity={0.5} floatIntensity={1}>
        <mesh ref={knotRef} position={[0, 0.15, 0]}>
          <torusKnotGeometry args={[1.25, 0.32, 220, 32]} />
          <meshStandardMaterial color="#2563EB" metalness={0.55} roughness={0.25} />
        </mesh>
      </Float>

      <mesh ref={ringRef} rotation={[0.65, 0.15, 0.25]}>
        <torusGeometry args={[2.25, 0.06, 16, 120]} />
        <meshStandardMaterial color="#14B8A6" metalness={0.75} roughness={0.2} />
      </mesh>

      <mesh ref={wireSphereRef}>
        <sphereGeometry args={[1.95, 24, 24]} />
        <meshStandardMaterial color="#38BDF8" wireframe transparent opacity={0.25} />
      </mesh>

      <mesh ref={orbitARef}>
        <icosahedronGeometry args={[0.2, 1]} />
        <meshStandardMaterial color="#93C5FD" metalness={0.4} roughness={0.4} />
      </mesh>
      <mesh ref={orbitBRef}>
        <octahedronGeometry args={[0.22, 0]} />
        <meshStandardMaterial color="#5EEAD4" metalness={0.35} roughness={0.45} />
      </mesh>
      <mesh ref={orbitCRef}>
        <dodecahedronGeometry args={[0.18, 0]} />
        <meshStandardMaterial color="#BFDBFE" metalness={0.5} roughness={0.3} />
      </mesh>
    </group>
  );
}

export default function LandingHeroScene() {
  return (
    <div className="absolute inset-0">
      <Canvas camera={{ position: [0, 0, 7], fov: 48 }} dpr={[1, 1.8]}>
        <color attach="background" args={["#020617"]} />
        <fog attach="fog" args={["#020617", 8, 17]} />
        <ambientLight intensity={0.35} />
        <pointLight position={[3.8, 3.6, 3.6]} intensity={14} color="#60A5FA" />
        <pointLight position={[-3.4, -2.2, 2.2]} intensity={8} color="#2DD4BF" />
        <pointLight position={[0, -3, 5]} intensity={4} color="#1D4ED8" />
        <Stars radius={45} depth={20} count={1500} factor={2.2} saturation={0} fade speed={0.75} />
        <AnimatedMeshes />
      </Canvas>
    </div>
  );
}
