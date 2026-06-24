import { useCallback, useEffect, useState } from "react";
import CreateUrlForm from "./components/CreateUrlForm";
import ResultCard from "./components/ResultCard";
import UrlList from "./components/UrlList";
import Toast, { type ToastState } from "./components/Toast";
import Logo from "./components/Logo";
import { ApiError, createUrl, deleteUrl, listUrls } from "./api/urls";
import { copyToClipboard } from "./utils/format";
import type { UrlResponse } from "./types";

export default function App() {
  const [items, setItems] = useState<UrlResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [latest, setLatest] = useState<UrlResponse | null>(null);
  const [toast, setToast] = useState<ToastState | null>(null);

  const notify = useCallback((kind: ToastState["kind"], message: string) => {
    setToast({ kind, message });
  }, []);

  const refresh = useCallback(async () => {
    setLoading(true);
    try {
      setItems(await listUrls(50));
    } catch (err) {
      notify("error", err instanceof ApiError ? err.message : "Failed to load URLs");
    } finally {
      setLoading(false);
    }
  }, [notify]);

  useEffect(() => {
    void refresh();
  }, [refresh]);

  async function handleCreate(url: string, ttlDays?: number) {
    setSubmitting(true);
    try {
      const created = await createUrl({ url, ttlDays });
      setLatest(created);
      notify("success", `Short link created: ${created.shortCode}`);
      await refresh();
    } catch (err) {
      notify("error", err instanceof ApiError ? err.message : "Failed to create short link");
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDelete(code: string) {
    try {
      await deleteUrl(code);
      setItems((prev) => prev.filter((i) => i.shortCode !== code));
      if (latest?.shortCode === code) setLatest(null);
      notify("success", `Deleted ${code}`);
    } catch (err) {
      notify("error", err instanceof ApiError ? err.message : "Failed to delete");
    }
  }

  async function handleCopy(text: string) {
    const ok = await copyToClipboard(text);
    notify(ok ? "success" : "error", ok ? "Copied to clipboard" : "Copy failed");
  }

  return (
    <div className="flex min-h-screen flex-col bg-slate-100 text-slate-900">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-4xl items-center gap-3 px-6 py-5">
          <Logo className="h-11 w-11 shrink-0 drop-shadow-sm" />
          <div>
            <h1 className="bg-gradient-to-r from-indigo-600 to-violet-600 bg-clip-text text-xl font-bold tracking-tight text-transparent">
              URL Shortener
            </h1>
            <p className="text-sm text-slate-500">
              Create, track and manage short links — powered by the Spring Boot API.
            </p>
          </div>
        </div>
      </header>

      <main className="mx-auto flex max-w-4xl flex-col gap-6 px-6 py-8">
        <CreateUrlForm onSubmit={handleCreate} submitting={submitting} />
        {latest && <ResultCard item={latest} onCopy={handleCopy} />}
        <UrlList
          items={items}
          loading={loading}
          onCopy={handleCopy}
          onDelete={handleDelete}
          onRefresh={refresh}
        />
      </main>

      <footer className="mt-auto border-t border-slate-200 bg-white">
        <div className="mx-auto flex max-w-4xl flex-col items-center justify-between gap-3 px-6 py-5 text-sm text-slate-500 sm:flex-row">
          <div className="flex items-center gap-2">
            <Logo className="h-5 w-5" />
            <span>URL Shortener</span>
          </div>
          <p>
            Built with React, Tailwind CSS &amp; Spring Boot.
          </p>
          <p className="text-slate-400">
            &copy; {new Date().getFullYear()} · Learning project
          </p>
        </div>
      </footer>

      <Toast toast={toast} onDismiss={() => setToast(null)} />
    </div>
  );
}
