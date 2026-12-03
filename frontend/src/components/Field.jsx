export default function Field({ icon: Icon, right, ...props }) {
  return (
    <label className="relative block">
      <Icon size={18} className="absolute left-3.5 top-1/2 -translate-y-1/2 opacity-50" />
      <input {...props} className="input !pl-11 !pr-11" />
      {right && <span className="absolute right-3 top-1/2 -translate-y-1/2">{right}</span>}
    </label>
  );
}
