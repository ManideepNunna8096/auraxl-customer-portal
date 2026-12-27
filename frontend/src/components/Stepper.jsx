import { MAIN_STEPS, STATUS_LABEL, stepIndexOf } from "../lib/status.js";

export default function Stepper({ status }) {
  const index = stepIndexOf(status);
  if (index === -1) {
    return <div className="banner">This request is {STATUS_LABEL[status].toLowerCase()}.</div>;
  }
  const current = status === "CLOSED" ? MAIN_STEPS.length : index;

  return (
    <ol className="stepper card">
      {MAIN_STEPS.map((step, i) => {
        const state = i < current ? "done" : i === current ? "current" : "todo";
        return (
          <li key={step} className={`step step--${state}`}>
            <span className="step__dot">{state === "done" ? "✓" : i + 1}</span>
            <span>{STATUS_LABEL[step]}</span>
          </li>
        );
      })}
    </ol>
  );
}