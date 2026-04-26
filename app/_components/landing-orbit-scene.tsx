"use client";

import { Canvas, useFrame } from "@react-three/fiber";
import { useRef } from "react";
import type { Group, Mesh } from "three";

function MiniOrbit() {
  const rootRef = useRef<Group>(null);
  const coreRef = useRef<Mesh>(null);
  const ringRef = useRef<Mesh>(null);

  useFrame((state, delta) => {
    if (rootRef.current) {
      rootRef.current.rotation.y += delta * 0.4;
      rootRef.current.rotation.x = state.pointer.y * 0.25;
    }
    if (coreRef.current) {
      coreRef.current.rotation.x += delta * 0.55;
      coreRef.current.rotation.z += delta * 0.32;
    }
    if (ringRef.current) {
      ringRef.current.rotation.z -= delta * 0.45;
    }
  });

  return (
    <group ref={rootRef}>
      <mesh ref={coreRef}>
        <icosahedronGeometry args={[0.95, 2]} />
        <meshStandardMaterial color="#2563EB" metalness={0.5} roughness={0.3} />
      </mesh>
      <mesh ref={ringRef} rotation={[0.7, 0.2, 0]}>
        <torusGeometry args={[1.8, 0.08, 16, 110]} />
        <meshStandardMaterial color="#14B8A6" metalness={0.7} roughness={0.2} />
      </mesh>
      <mesh position={[1.7, 0.7, 0.3]}>
        <sphereGeometry args={[0.2, 24, 24]} />
        <meshStandardMaterial color="#7DD3FC" />
      </mesh>
      <mesh position={[-1.5, -0.5, -0.2]}>
        <sphereGeometry args={[0.16, 24, 24]} />
        <meshStandardMaterial color="#5EEAD4" />
      </mesh>
    </group>
  );
}

export default function LandingOrbitScene() {
  return (
    <div className="h-56 w-full rounded-xl border border-border bg-slate-950/95">
      <Canvas camera={{ position: [0, 0, 4.8], fov: 48 }} dpr={[1, 1.6]}>
        <ambientLight intensity={0.5} />
        <pointLight position={[2.6, 2.6, 3]} intensity={12} color="#60A5FA" />
        <pointLight position={[-2.4, -2, 2]} intensity={8} color="#2DD4BF" />
        <MiniOrbit />
      </Canvas>
    </div>
  );
}
