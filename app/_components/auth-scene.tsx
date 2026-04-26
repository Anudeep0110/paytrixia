"use client";

import { Float } from "@react-three/drei";
import { Canvas, useFrame } from "@react-three/fiber";
import { useRef } from "react";
import type { Group, Mesh } from "three";

function AuthShapes() {
  const rootRef = useRef<Group>(null);
  const knotRef = useRef<Mesh>(null);
  const ringRef = useRef<Mesh>(null);

  useFrame((state, delta) => {
    if (rootRef.current) {
      rootRef.current.rotation.y += delta * 0.22;
      rootRef.current.rotation.x = state.pointer.y * 0.2;
      rootRef.current.rotation.z = state.pointer.x * 0.1;
    }
    if (knotRef.current) {
      knotRef.current.rotation.x += delta * 0.35;
      knotRef.current.rotation.y += delta * 0.45;
    }
    if (ringRef.current) {
      ringRef.current.rotation.z -= delta * 0.28;
    }
  });

  return (
    <group ref={rootRef}>
      <Float speed={1.4} rotationIntensity={0.6} floatIntensity={1.2}>
        <mesh ref={knotRef}>
          <torusKnotGeometry args={[1.05, 0.24, 180, 24]} />
          <meshStandardMaterial color="#2563EB" metalness={0.55} roughness={0.25} />
        </mesh>
      </Float>
      <mesh ref={ringRef} rotation={[0.7, 0.2, 0.15]}>
        <torusGeometry args={[1.85, 0.06, 14, 100]} />
        <meshStandardMaterial color="#14B8A6" metalness={0.72} roughness={0.2} />
      </mesh>
      <mesh position={[1.55, 0.85, 0.2]}>
        <icosahedronGeometry args={[0.2, 1]} />
        <meshStandardMaterial color="#7DD3FC" />
      </mesh>
      <mesh position={[-1.45, -0.9, -0.2]}>
        <octahedronGeometry args={[0.18, 0]} />
        <meshStandardMaterial color="#5EEAD4" />
      </mesh>
    </group>
  );
}

export default function AuthScene() {
  return (
    <div className="absolute inset-0">
      <Canvas camera={{ position: [0, 0, 5.2], fov: 45 }} dpr={[1, 1.8]}>
        <color attach="background" args={["#020617"]} />
        <fog attach="fog" args={["#020617", 6, 14]} />
        <ambientLight intensity={0.35} />
        <pointLight position={[3.2, 2.8, 3]} intensity={11} color="#60A5FA" />
        <pointLight position={[-2.8, -2.2, 2.4]} intensity={7} color="#2DD4BF" />
        <AuthShapes />
      </Canvas>
    </div>
  );
}
