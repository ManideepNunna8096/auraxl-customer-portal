import { useEffect, useMemo, useState } from "react";
import { api } from "../api/client.js";
import { CATEGORY_LABEL, INTERFACES, PRIORITIES, VOLTAGE_CLASSES } from "../lib/status.js";

function toggle(setter, value) {
  setter((prev) => {
    const next = new Set(prev);
    if (next.has(value)) next.delete(value); else next.add(value);
    return next;
  });
}

function FieldError({ errors, name }) {
  return errors[name] ? <span className="field-error">{errors[name]}</span> : null;
}

export default function RequestForm({ initial, onSubmit, submitLabel }) {
  const [title, setTitle] = useState(initial?.title ?? "");
  const [eutName, setEutName] = useState(initial?.eutName ?? "");
  const [eutDescription, setEutDescription] = useState(initial?.eutDescription ?? "");
  const [voltage, setVoltage] = useState(new Set(initial?.voltageClasses ?? []));
  const [interfaces, setInterfaces] = useState(new Set(initial?.interfaces ?? []));
  const [standardIds, setStandardIds] = useState(new Set((initial?.standards ?? []).map((s) => s.id)));
  const [priority, setPriority] = useState(initial?.priority ?? "NORMAL");
  const [targetDate, setTargetDate] = useState(initial?.targetReportDate ?? "");

  const [standards, setStandards] = useState([]);
  const [error, setError] = useState("");
  const [fieldErrors, setFieldErrors] = useState({});
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    api.standards().then(setStandards).catch((e) => setError(e.message));
  }, []);

  const grouped = useMemo(() => {
    const groups = {};
    standards.forEach((s) => { (groups[s.category] ??= []).push(s); });
    return groups;
  }, [standards]);

  async function handleSubmit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    setFieldErrors({});
    try {
      await onSubmit({
        title,
        eutName,
        eutDescription,
        voltageClasses: [...voltage],
        interfaces: [...interfaces],
        standardIds: [...standardIds],
        priority,
        targetReportDate: targetDate || null,
      });
    } catch (e) {
      setError(e.message);
      setFieldErrors(e.errors ?? {});
      setBusy(false);
    }
  }

  return (
    <form className="card" onSubmit={handleSubmit}>
      {error && <p className="alert" role="alert" style={{ marginBottom: 14 }}>{error}</p>}

      <div className="field">
        <label htmlFor="title">Request title</label>
        <input id="title" value={title} onChange={(e) => setTitle(e.target.value)} />
        <FieldError errors={fieldErrors} name="title" />
      </div>
      <div className="field">
        <label htmlFor="eut">EUT name</label>
        <input id="eut" value={eutName} onChange={(e) => setEutName(e.target.value)} />
        <FieldError errors={fieldErrors} name="eutName" />
      </div>
      <div className="field">
        <label htmlFor="desc">EUT description</label>
        <textarea id="desc" rows={4} value={eutDescription} onChange={(e) => setEutDescription(e.target.value)} />
        <FieldError errors={fieldErrors} name="eutDescription" />
      </div>

      <div className="field">
        <span className="label">Voltage class</span>
        <div>
          {VOLTAGE_CLASSES.map((v) => (
            <button type="button" key={v} className={"chip" + (voltage.has(v) ? " chip--on" : "")}
              aria-pressed={voltage.has(v)} onClick={() => toggle(setVoltage, v)}>{v}</button>
          ))}
        </div>
        <FieldError errors={fieldErrors} name="voltageClasses" />
      </div>

      <div className="field">
        <span className="label">Interfaces</span>
        <div>
          {Object.entries(INTERFACES).map(([key, label]) => (
            <button type="button" key={key} className={"chip" + (interfaces.has(key) ? " chip--on" : "")}
              aria-pressed={interfaces.has(key)} onClick={() => toggle(setInterfaces, key)}>{label}</button>
          ))}
        </div>
      </div>

      <div className="field">
        <span className="label">Test standards</span>
        {Object.entries(grouped).map(([category, items]) => (
          <div className="standards-group" key={category}>
            <strong>{CATEGORY_LABEL[category] ?? category}</strong>
            {items.map((s) => (
              <label key={s.id}>
                <input type="checkbox" checked={standardIds.has(s.id)} onChange={() => toggle(setStandardIds, s.id)} />
                {s.code} <span className="muted">· {s.title}</span>
              </label>
            ))}
          </div>
        ))}
        <FieldError errors={fieldErrors} name="standardIds" />
      </div>

      <div className="row">
        <div className="field">
          <label htmlFor="priority">Priority</label>
          <select id="priority" value={priority} onChange={(e) => setPriority(e.target.value)}>
            {PRIORITIES.map((p) => <option key={p} value={p}>{p}</option>)}
          </select>
        </div>
        <div className="field">
          <label htmlFor="date">Target report date</label>
          <input id="date" type="date" value={targetDate} onChange={(e) => setTargetDate(e.target.value)} />
          <FieldError errors={fieldErrors} name="targetReportDate" />
        </div>
      </div>

      <button className="btn btn--primary" disabled={busy}>{busy ? "Saving…" : submitLabel}</button>
    </form>
  );
}