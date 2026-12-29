import { useCallback, useEffect, useState } from "react";
import axios from "axios";
import API_BASE_URL from "../../services/api";
import { AlertCircle, CheckCircle2, RefreshCw, ShieldAlert } from "lucide-react";

type ResolutionOutcome =
  | "COMPLETION_APPROVED"
  | "RESCHEDULE_REQUIRED"
  | "CANCELLATION_CONFIRMED"
  | "DISPUTE_REJECTED";

interface DisputeBooking {
  id: number;
  jobTitle: string;
  workerName: string;
  companyName: string;
  startDateTime: string;
  endDateTime: string;
  status: string;
  agreedAmount: number;
  disputeType: string | null;
  disputeReason: string | null;
  disputeRaisedAt: string | null;
}

const API_URL = API_BASE_URL;

export default function AdminDisputes() {
  const [disputes, setDisputes] = useState<DisputeBooking[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [workingId, setWorkingId] = useState<number | null>(null);

  const fetchDisputes = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const token = localStorage.getItem("token");
      const response = await axios.get<DisputeBooking[]>(
        `${API_URL}/api/bookings/admin/disputes`,
        { headers: { Authorization: `Bearer ${token}` } }
      );
      setDisputes(Array.isArray(response.data) ? response.data : []);
    } catch (err) {
      console.error(err);
      setError("Unable to load disputes. Please verify administrator access and try again.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchDisputes();
  }, [fetchDisputes]);

  const resolve = async (booking: DisputeBooking, outcome: ResolutionOutcome) => {
    const notes = window.prompt("Enter the administrator's resolution notes:");
    if (!notes || !notes.trim()) return;
    if (notes.trim().length > 1000) {
      alert("Resolution notes cannot exceed 1000 characters.");
      return;
    }

    const labels: Record<ResolutionOutcome, string> = {
      COMPLETION_APPROVED: "Approve completion",
      RESCHEDULE_REQUIRED: "Require rescheduling",
      CANCELLATION_CONFIRMED: "Confirm cancellation",
      DISPUTE_REJECTED: "Reject dispute",
    };

    if (!window.confirm(`${labels[outcome]} for booking #${booking.id}? This records the decision; it does not automatically issue a refund.`)) {
      return;
    }

    setWorkingId(booking.id);
    try {
      const token = localStorage.getItem("token");
      await axios.post(
        `${API_URL}/api/bookings/${booking.id}/resolve`,
        { outcome, notes: notes.trim() },
        { headers: { Authorization: `Bearer ${token}` } }
      );
      await fetchDisputes();
      alert("Dispute resolution recorded successfully.");
    } catch (err) {
      console.error(err);
      alert(axios.isAxiosError(err)
        ? err.response?.data?.message || "Unable to resolve dispute."
        : "Unable to resolve dispute.");
    } finally {
      setWorkingId(null);
    }
  };

  return (
    <main className="min-h-screen bg-gray-50 px-4 py-8 sm:px-6 lg:px-8">
      <div className="mx-auto max-w-6xl">
        <header className="mb-8 flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
          <div>
            <div className="mb-2 flex items-center gap-2 text-sm font-semibold text-blue-700">
              <ShieldAlert size={18} /> Administrator Workspace
            </div>
            <h1 className="text-3xl font-bold text-gray-900">Dispute Management</h1>
            <p className="mt-2 text-gray-500">Review booking disputes and record resolution decisions.</p>
          </div>
          <button onClick={fetchDisputes} disabled={loading} className="inline-flex items-center gap-2 rounded-xl border bg-white px-4 py-3 font-semibold text-gray-700 hover:bg-gray-100 disabled:opacity-50">
            <RefreshCw size={17} className={loading ? "animate-spin" : ""} /> Refresh
          </button>
        </header>

        {error && <div className="mb-5 flex items-center gap-2 rounded-xl border border-red-200 bg-red-50 p-4 text-red-700"><AlertCircle size={18} />{error}</div>}

        {loading ? (
          <div className="rounded-xl bg-white p-12 text-center text-gray-500">Loading disputes...</div>
        ) : disputes.length === 0 ? (
          <div className="rounded-2xl border bg-white p-12 text-center">
            <CheckCircle2 className="mx-auto h-10 w-10 text-green-600" />
            <h2 className="mt-4 text-xl font-bold text-gray-900">No open disputes</h2>
            <p className="mt-2 text-gray-500">New employer disputes will appear here.</p>
          </div>
        ) : (
          <div className="space-y-5">
            {disputes.map((booking) => (
              <article key={booking.id} className="rounded-2xl border border-gray-200 bg-white p-5 shadow-sm sm:p-6">
                <div className="flex flex-wrap items-center justify-between gap-3">
                  <div>
                    <span className="rounded-md bg-gray-100 px-2.5 py-1 text-xs font-semibold text-gray-600">Booking #{booking.id}</span>
                    <h2 className="mt-3 text-xl font-bold text-gray-900">{booking.jobTitle}</h2>
                  </div>
                  <span className="rounded-full bg-red-100 px-3 py-1.5 text-xs font-bold text-red-700">UNDER DISPUTE</span>
                </div>
                <div className="mt-5 grid gap-4 sm:grid-cols-2">
                  <div className="rounded-xl bg-gray-50 p-4"><p className="text-xs uppercase text-gray-500">Worker</p><p className="mt-1 font-semibold">{booking.workerName}</p></div>
                  <div className="rounded-xl bg-gray-50 p-4"><p className="text-xs uppercase text-gray-500">Employer</p><p className="mt-1 font-semibold">{booking.companyName}</p></div>
                  <div className="rounded-xl bg-gray-50 p-4"><p className="text-xs uppercase text-gray-500">Dispute type</p><p className="mt-1 font-semibold">{(booking.disputeType || "COMPLETION").replaceAll("_", " ")}</p></div>
                  <div className="rounded-xl bg-gray-50 p-4"><p className="text-xs uppercase text-gray-500">Agreed amount</p><p className="mt-1 font-semibold">₹{Number(booking.agreedAmount || 0).toLocaleString("en-IN")}</p></div>
                </div>
                <div className="mt-4 rounded-xl border border-red-100 bg-red-50 p-4">
                  <p className="text-sm font-semibold text-red-800">Employer's reason</p>
                  <p className="mt-2 whitespace-pre-wrap text-sm text-gray-700">{booking.disputeReason || "No reason supplied"}</p>
                  {booking.disputeRaisedAt && <p className="mt-2 text-xs text-gray-500">Raised: {new Date(booking.disputeRaisedAt).toLocaleString("en-IN")}</p>}
                </div>
                <div className="mt-5">
                  <p className="mb-3 text-sm font-semibold text-gray-800">Record a resolution</p>
                  <div className="flex flex-wrap gap-2">
                    {booking.disputeType === "COMPLETION" && (
                      <button disabled={workingId === booking.id} onClick={() => resolve(booking, "COMPLETION_APPROVED")} className="rounded-lg bg-green-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-green-700 disabled:opacity-50">Approve Completion</button>
                    )}
                    <button disabled={workingId === booking.id} onClick={() => resolve(booking, "RESCHEDULE_REQUIRED")} className="rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50">Require Rescheduling</button>
                    <button disabled={workingId === booking.id} onClick={() => resolve(booking, "CANCELLATION_CONFIRMED")} className="rounded-lg border border-red-300 bg-white px-4 py-2.5 text-sm font-semibold text-red-700 hover:bg-red-50 disabled:opacity-50">Confirm Cancellation</button>
                    <button disabled={workingId === booking.id} onClick={() => resolve(booking, "DISPUTE_REJECTED")} className="rounded-lg border border-gray-300 bg-white px-4 py-2.5 text-sm font-semibold text-gray-700 hover:bg-gray-50 disabled:opacity-50">Reject Dispute</button>
                  </div>
                  <p className="mt-3 text-xs text-gray-500">Refunds are not issued automatically. Any refund must be reviewed and processed separately through the payment provider.</p>
                </div>
              </article>
            ))}
          </div>
        )}
      </div>
    </main>
  );
}
