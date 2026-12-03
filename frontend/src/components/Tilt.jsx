import { motion, useMotionValue, useSpring, useTransform } from 'framer-motion';

// 3D tilt-on-hover wrapper; extra props (onClick, className...) pass through
export default function Tilt({ children, max = 8, ...rest }) {
  const x = useMotionValue(0), y = useMotionValue(0);
  const cfg = { stiffness: 200, damping: 20 };
  const rotateX = useSpring(useTransform(y, [-0.5, 0.5], [max, -max]), cfg);
  const rotateY = useSpring(useTransform(x, [-0.5, 0.5], [-max, max]), cfg);
  const move = (e) => {
    const r = e.currentTarget.getBoundingClientRect();
    x.set((e.clientX - r.left) / r.width - 0.5);
    y.set((e.clientY - r.top) / r.height - 0.5);
  };
  return (
    <motion.div onMouseMove={move} onMouseLeave={() => { x.set(0); y.set(0); }}
      style={{ rotateX, rotateY, transformPerspective: 800 }} {...rest}>
      {children}
    </motion.div>
  );
}
