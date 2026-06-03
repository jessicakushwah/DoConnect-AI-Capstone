export default function ProjectNote({ title, children }) {
  return (
    <section className="right-panel">
      <h3>{title}</h3>
      <p>{children}</p>
    </section>
  );
}
