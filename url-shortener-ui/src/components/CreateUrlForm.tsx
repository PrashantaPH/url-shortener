import { useState, type FormEvent } from "react";

interface CreateUrlFormProps {
  onSubmit: (url: string, ttlDays?: number) => Promise<void>;
  submitting: boolean;
}

const URL_PATTERN = /^https?:\/\/.+/;

export default function CreateUrlForm({ onSubmit, submitting }: CreateUrlFormProps) {
  const [url, setUrl] = useState("");
  const [ttlDays, setTtlDays] = useState("");
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);

    if (!URL_PATTERN.test(url.trim())) {
      setError("URL must start with http:// or https://");
      return;
    }

    let ttl: number | undefined;
    if (ttlDays.trim() !== "") {
      const parsed = Number(ttlDays);
      if (!Number.isInteger(parsed) || parsed < 0) {
        setError("TTL (days) must be 0 or a positive whole number");
        return;
      }
      ttl = parsed;
    }

    await onSubmit(url.trim(), ttl);
    setUrl("");
    setTtlDays("");
  }

  return (
    <form
      onSubmit={handleSubmit}
      className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm"
    >
      <div className="flex flex-col gap-4 sm:flex-row sm:items-end">
        <div className="flex-1">
          <label
            htmlFor="url"
            className="mb-1 block text-sm font-medium text-slate-700"
          >
            Long URL
          </label>
          <input
            id="url"
            type="text"
            value={url}
            onChange={(e) => setUrl(e.target.value)}
            placeholder="https://example.com/some/very/long/path"
            className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200"
          />
        </div>

        <div className="w-full sm:w-32">
          <label
            htmlFor="ttl"
            className="mb-1 block text-sm font-medium text-slate-700"
          >
            TTL (days)
          </label>
          <input
            id="ttl"
            type="number"
            min={0}
            value={ttlDays}
            onChange={(e) => setTtlDays(e.target.value)}
            placeholder="30"
            className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200"
          />
        </div>

        <button
          type="submit"
          disabled={submitting}
          className="rounded-lg bg-indigo-600 px-5 py-2 text-sm font-semibold text-white transition hover:bg-indigo-700 disabled:cursor-not-allowed disabled:opacity-60"
        >
          {submitting ? "Shortening…" : "Shorten"}
        </button>
      </div>

      {error && <p className="mt-3 text-sm text-rose-600">{error}</p>}
      <p className="mt-3 text-xs text-slate-400">
        Leave TTL empty to use the server default. Use 0 for a link that never
        expires.
      </p>
    </form>
  );
}
