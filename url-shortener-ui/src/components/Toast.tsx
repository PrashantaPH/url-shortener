import { useEffect } from "react";

export type ToastKind = "success" | "error";

export interface ToastState {
  kind: ToastKind;
  message: string;
}

interface ToastProps {
  toast: ToastState | null;
  onDismiss: () => void;
}

export default function Toast({ toast, onDismiss }: ToastProps) {
  useEffect(() => {
    if (!toast) return;
    const t = setTimeout(onDismiss, 4000);
    return () => clearTimeout(t);
  }, [toast, onDismiss]);

  if (!toast) return null;

  const styles =
    toast.kind === "success"
      ? "bg-emerald-600/95 border-emerald-400"
      : "bg-rose-600/95 border-rose-400";

  return (
    <div className="fixed bottom-6 right-6 z-50">
      <div
        role="status"
        className={`flex items-center gap-3 rounded-lg border px-4 py-3 text-sm text-white shadow-lg ${styles}`}
      >
        <span>{toast.message}</span>
        <button
          onClick={onDismiss}
          className="rounded px-1 text-white/80 hover:text-white"
          aria-label="Dismiss"
        >
          ✕
        </button>
      </div>
    </div>
  );
}
