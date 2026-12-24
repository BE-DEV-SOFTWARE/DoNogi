import { format } from "date-fns";
import { Calendar as CalendarIcon } from "lucide-react";

import { Button } from "@/components/ui/button";
import { Calendar } from "@/components/ui/calendar";
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "@/components/ui/popover";
import { cn } from "@/utils";

interface DatePickerProps {
  onChange?: (v?: Date) => void;
  value: Date;
}

export const DatePicker = ({ onChange, value }: DatePickerProps) => {
  return (
    <Popover>
      <PopoverTrigger asChild>
        <Button
          variant={"outline"}
          className={cn("justify-start text-left font-normal h-14 w-full")}
        >
          <CalendarIcon className="mr-4 h-4 w-4" />
          {format(value, "PPP")}
        </Button>
      </PopoverTrigger>
      <PopoverContent className="w-auto p-0">
        <Calendar
          mode="single"
          selected={value}
          onSelect={onChange}
          required
          defaultMonth={value}
          autoFocus
          disabled={[{ after: new Date() }]}
        />
      </PopoverContent>
    </Popover>
  );
};
