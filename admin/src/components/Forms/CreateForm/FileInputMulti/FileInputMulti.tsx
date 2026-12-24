import { FormikErrors } from "formik";
import { useState } from "react";
import { FieldError } from "../../components/FieldError/FieldError";
import { AdFormValues } from "../../types/AdForm.types";

const guardMaxImgNo = (files: File[]) => {
  return [...files].slice(0, 4);
};

interface FileInputMultiProps {
  onFileSelect: (files: File[]) => void;
  errors?: FormikErrors<AdFormValues>;
}

export const FileInputMulti = ({
  onFileSelect,
  errors,
}: FileInputMultiProps) => {
  const [files, setFiles] = useState<File[]>([]);

  const renderPreview = () => {
    return (
      <div className="flex flex-warp shrink gap-3">
        {[...files].map((f, i) => (
          <img
            key={i}
            src={URL.createObjectURL(f)}
            className="max-h-[6.875rem]  border-black border-solid border rounded-xl"
          />
        ))}
      </div>
    );
  };

  return (
    <div>
      {errors?.file ? <FieldError error={errors.file} /> : null}
      <input
        className="pb-3"
        type="file"
        accept="image/*"
        multiple
        onChange={(e) => {
          onFileSelect(guardMaxImgNo([...(e.target.files || [])]));
          setFiles(guardMaxImgNo([...(e.target.files || [])]));
        }}
      />
      {/* {renderFileList()} */}
      {renderPreview()}
      <p>Number of files selected: {files.length}</p>
    </div>
  );
};
