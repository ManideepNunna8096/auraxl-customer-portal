import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { api } from "../api/client.js";
import RequestForm from "../components/RequestForm.jsx";

export default function EditRequestPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [request, setRequest] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    api.getRequest(id).then(setRequest).catch((e) => setError(e.message));
  }, [id]);

  async function submit(payload) {
    await api.updateRequest(id, { ...payload, version: request.version });
    navigate(`/requests/${id}`);
  }

  if (error) return <p className="alert" role="alert">{error}</p>;
  if (!request) return <p className="muted">Loading…</p>;

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Edit {request.requestNo}</h1>
          <p className="muted">Changes are allowed until the review starts, or when more information is requested.</p>
        </div>
      </div>
      <RequestForm initial={request} onSubmit={submit} submitLabel="Save changes" />
    </>
  );
}