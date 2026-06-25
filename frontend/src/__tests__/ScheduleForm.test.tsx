import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import { ScheduleForm } from "@/components/ScheduleForm";
import type { Vehicle } from "@/lib/api-client";

const vehicles: Vehicle[] = [
  { id: 1, name: "Tesla", model: "Model 3", batteryCapacityKwh: 82, currentChargePercent: 30, targetChargePercent: 80, maxCostCap: 5 },
  { id: 2, name: "Rivian", model: "R1T", batteryCapacityKwh: 135, currentChargePercent: 50, targetChargePercent: 90, maxCostCap: 10 },
];

describe("ScheduleForm", () => {
  it("renders vehicle options", () => {
    render(<ScheduleForm vehicles={vehicles} onSubmit={jest.fn()} onClose={jest.fn()} loading={false} />);
    expect(screen.getByText(/Tesla \(Model 3\)/)).toBeInTheDocument();
    expect(screen.getByText(/Rivian \(R1T\)/)).toBeInTheDocument();
  });

  it("calls onSubmit with correct vehicleId and target", async () => {
    const onSubmit = jest.fn().mockResolvedValue(undefined);
    render(<ScheduleForm vehicles={vehicles} onSubmit={onSubmit} onClose={jest.fn()} loading={false} />);

    fireEvent.click(screen.getByText("Request Schedule"));

    await waitFor(() => {
      expect(onSubmit).toHaveBeenCalledWith(vehicles[0].id, 80);
    });
  });

  it("calls onClose when Cancel is clicked", () => {
    const onClose = jest.fn();
    render(<ScheduleForm vehicles={vehicles} onSubmit={jest.fn()} onClose={onClose} loading={false} />);
    fireEvent.click(screen.getByText("Cancel"));
    expect(onClose).toHaveBeenCalled();
  });

  it("disables submit button when loading", () => {
    render(<ScheduleForm vehicles={vehicles} onSubmit={jest.fn()} onClose={jest.fn()} loading={true} />);
    expect(screen.getByText("Requesting…")).toBeDisabled();
  });
});
