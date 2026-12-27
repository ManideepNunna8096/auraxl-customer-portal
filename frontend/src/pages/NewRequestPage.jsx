import { useNavigate } from "react-router-dom";
import { api } from "../api/client.js";
import RequestForm from "../components/RequestForm.jsx";

export default function NewRequestPage() {
  const navigate = useNavigate();

  async function submit(payload) {
    const created = await api.createRequest(payload);
    navigate(`/requests/${created.id}`);
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h1>New Test Request</h1>
          <p className="muted">Describe your product and the tests you need.</p>
        </div>
      </div>
      <RequestForm onSubmit={submit} submitLabel="Submit request" />
    </>
  );
}