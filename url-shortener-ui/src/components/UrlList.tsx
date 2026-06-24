import type { UrlResponse } from "../types";
import { formatDate } from "../utils/format";

interface UrlListProps {
  items: UrlResponse[];
  loading: boolean;
  onCopy: (text: string) => void;
  onDelete: (code: string) => void;
  onRefresh: () => void;
}

export default function UrlList({
  items,
  loading,
  onCopy,
  onDelete,
  onRefresh,
}: UrlListProps) {
  return (
    <section className="rounded-xl border border-slate-200 bg-white shadow-sm">
      <header className="flex items-center justify-between border-b border-slate-100 px-5 py-4">
        <h2 className="text-sm font-semibold text-slate-700">
          Short URLs{" "}
          <span className="ml-1 rounded-full bg-slate-100 px-2 py-0.5 text-xs text-slate-500">
            {items.length}
          </span>
        </h2>
        <button
          onClick={onRefresh}
          className="rounded-md border border-slate-300 px-3 py-1 text-xs font-medium text-slate-600 hover:bg-slate-50"
        >
          Refresh
        </button>
      </header>

      {loading ? (
        <p className="px-5 py-10 text-center text-sm text-slate-400">Loading…</p>
      ) : items.length === 0 ? (
        <p className="px-5 py-10 text-center text-sm text-slate-400">
          No short URLs yet. Create one above.
        </p>
      ) : (
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-50 text-xs uppercase tracking-wide text-slate-500">
              <tr>
                <th className="px-5 py-3 font-medium">Short</th>
                <th className="px-5 py-3 font-medium">Original</th>
                <th className="px-5 py-3 font-medium text-right">Clicks</th>
                <th className="px-5 py-3 font-medium">Created</th>
                <th className="px-5 py-3 font-medium">Expires</th>
                <th className="px-5 py-3 font-medium text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {items.map((item) => (
                <tr key={item.shortCode} className="hover:bg-slate-50/60">
                  <td className="px-5 py-3">
                    <a
                      href={item.shortLink}
                      target="_blank"
                      rel="noreferrer"
                      className="font-medium text-indigo-600 hover:underline"
                    >
                      {item.shortCode}
                    </a>
                  </td>
                  <td className="max-w-xs px-5 py-3">
                    <span
                      className="block truncate text-slate-600"
                      title={item.originalUrl}
                    >
                      {item.originalUrl}
                    </span>
                  </td>
                  <td className="px-5 py-3 text-right tabular-nums text-slate-700">
                    {item.clickCount}
                  </td>
                  <td className="whitespace-nowrap px-5 py-3 text-slate-500">
                    {formatDate(item.createdAt)}
                  </td>
                  <td className="whitespace-nowrap px-5 py-3 text-slate-500">
                    {formatDate(item.expiresAt)}
                  </td>
                  <td className="px-5 py-3">
                    <div className="flex justify-end gap-2">
                      <button
                        onClick={() => onCopy(item.shortLink)}
                        className="rounded-md border border-slate-300 px-2 py-1 text-xs text-slate-600 hover:bg-slate-100"
                      >
                        Copy
                      </button>
                      <button
                        onClick={() => onDelete(item.shortCode)}
                        className="rounded-md border border-rose-200 px-2 py-1 text-xs text-rose-600 hover:bg-rose-50"
                      >
                        Delete
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
