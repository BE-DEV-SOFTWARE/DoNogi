import { useEffect, useMemo } from "react";
import { FieldError } from "../../components/FieldError/FieldError";

interface FileInputMultiProps {
  files: File[];
  max: number;
  onFileSelect: (files: File[]) => void;
  error?: string;
}

export const FileInputMulti = ({
  files,
  max,
  onFileSelect,
  error,
}: FileInputMultiProps) => {
  const previews = useMemo(
    () => files.map((file) => URL.createObjectURL(file)),
    [files],
  );
  useEffect(() => () => previews.forEach(URL.revokeObjectURL), [previews]);

  return (
    <div>
      {error ? <FieldError error={error} /> : null}
      <input
        className="w-full max-w-full pb-2 text-sm"
        type="file"
        aria-label="Photos"
        accept="image/jpeg,image/png,image/webp"
        multiple
        disabled={max <= 0}
        onChange={(event) =>
          onFileSelect([...(event.target.files ?? [])].slice(0, max))
        }
      />
      <div className="flex flex-wrap shrink gap-3">
        {previews.map((url) => (
          <img
            key={url}
            src={url}
            alt=""
            className="size-20 rounded-lg border border-black/30 object-cover"
          />
        ))}
      </div>
      <p>
        {files.length} of {Math.max(max, 0)} new photos selected
      </p>
    </div>
  );
};
