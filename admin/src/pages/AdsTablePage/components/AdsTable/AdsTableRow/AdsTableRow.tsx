import { AdDTO } from "@/api/types";
import { CopyText } from "@/components/CopyText/CopyText";
import { TableCell, TableRow } from "@/components/Table/Table";
import { AdModal } from "../../AdModal/AdModal";
import styles from "./AdsTableRow.module.css";
import { AdType } from "@/helpers/enums";
import { Tag } from "@/components/Tag/Tag";

type AdsTableRowProps = AdDTO;

export const AdsTableRow = (props: AdsTableRowProps) => {
  return (
    <TableRow>
      <TableCell className="w-full font-semibold text-(--brown-dark) lg:w-auto">
        <div className="flex items-center gap-1">
          ID:
          <CopyText
            text={props.id}
            title="Copy id"
            className="min-w-0 lg:max-w-32 xl:max-w-none"
            textClassName="lg:truncate"
          />
        </div>
      </TableCell>
      <TableCell className="w-full break-all lg:w-auto">
        {props.author?.email ? (
          <CopyText
            text={props.author.email}
            title="Copy email"
            textClassName={styles.textGradient}
          />
        ) : (
          <p className={styles.textGradient}>MISSING</p>
        )}
      </TableCell>
      <TableCell>
        <p>{props.isVerified ? "Published" : "Waiting for validation"}</p>
      </TableCell>
      <TableCell>
        {props.adType === AdType.LostMyPet ? <Tag text="pet" /> : null}
        {props.adType === AdType.FoundAPet ? <Tag text="owner" /> : null}
      </TableCell>
      <TableCell className="ml-auto">
        <AdModal {...props} />
      </TableCell>
    </TableRow>
  );
};
