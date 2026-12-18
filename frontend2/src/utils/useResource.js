import { useCallback, useEffect, useRef, useState } from "react";

/**
 * Tải dữ liệu một lần theo `deps`, tự hủy request cũ khi deps đổi hoặc unmount.
 * `fetcher(signal)` trả về Promise. Có thể trì hoãn (debounce) qua `delay` (ms).
 */
export default function useResource(
  fetcher,
  deps,
  { delay = 0, enabled = true } = {},
) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(enabled);
  const [error, setError] = useState(null);
  const [revision, setRevision] = useState(0);
  const latest = useRef(fetcher);
  latest.current = fetcher;
  useEffect(() => {
    if (!enabled) {
      setLoading(false);
      return undefined;
    }
    const ctrl = new AbortController();
    setLoading(true);
    setError(null);
    const run = () =>
      latest
        .current(ctrl.signal)
        .then((v) => {
          if (!ctrl.signal.aborted) setData(v);
        })
        .catch((e) => {
          if (!ctrl.signal.aborted) setError(e);
        })
        .finally(() => {
          if (!ctrl.signal.aborted) setLoading(false);
        });
    const timer = delay ? setTimeout(run, delay) : null;
    if (!delay) run();
    return () => {
      if (timer) clearTimeout(timer);
      ctrl.abort();
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [...deps, revision, enabled]);
  const reload = useCallback(() => setRevision((x) => x + 1), []);
  return { data, setData, loading, error, reload };
}
