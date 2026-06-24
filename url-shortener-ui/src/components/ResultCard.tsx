import type { UrlResponse } from "../types";

interface ResultCardProps {
  item: UrlResponse;
  onCopy: (text: string) => void;
}

export default function ResultCard({ item, onCopy }: ResultCardProps) {
  return (
    <div className="rounded-xl border border-indigo-200 bg-indigo-50 p-5">
      <p className="text-xs font-semibold uppercase tracking-wide text-indigo-500">
        Your short link
      </p>
      <div className="mt-2 flex flex-wrap items-center gap-3">
        <a
          href={item.shortLink}
          target="_blank"
          rel="noreferrer"
          className="text-lg font-semibold text-indigo-700 underline decoration-indigo-300 underline-offset-2 hover:text-indigo-900"
        >
          {item.shortLink}
        </a>
        <button
          onClick={() => onCopy(item.shortLink)}
          className="rounded-md border border-indigo-300 bg-white px-3 py-1 text-xs font-medium text-indigo-700 hover:bg-indigo-100"
        >
          Copy
        </button>
        <a
          href={item.shortLink}
          target="_blank"
          rel="noreferrer"
          className="rounded-md border border-indigo-300 bg-white px-3 py-1 text-xs font-medium text-indigo-700 hover:bg-indigo-100"
        >
          Open ↗
        </a>
      </div>
      <p className="mt-2 truncate text-sm text-slate-500" title={item.originalUrl}>
        → {item.originalUrl}
      </p>
    </div>
  );
}
