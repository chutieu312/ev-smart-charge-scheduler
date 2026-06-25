import { render, screen, fireEvent } from "@testing-library/react";
import { VehicleCard } from "@/components/VehicleCard";
import type { Vehicle } from "@/lib/api-client";

const mockVehicle: Vehicle = {
  id: 1,
  name: "My Tesla",
  model: "Model 3 LR",
  batteryCapacityKwh: 82,
  currentChargePercent: 35,
  targetChargePercent: 80,
  maxCostCap: 5,
};

describe("VehicleCard", () => {
  it("renders vehicle name and model", () => {
    render(<VehicleCard vehicle={mockVehicle} onRequestSchedule={jest.fn()} onDelete={jest.fn()} />);
    expect(screen.getByText("My Tesla")).toBeInTheDocument();
    expect(screen.getByText("Model 3 LR")).toBeInTheDocument();
  });

  it("shows battery capacity badge", () => {
    render(<VehicleCard vehicle={mockVehicle} onRequestSchedule={jest.fn()} onDelete={jest.fn()} />);
    expect(screen.getByText("82 kWh")).toBeInTheDocument();
  });

  it("shows current charge percent", () => {
    render(<VehicleCard vehicle={mockVehicle} onRequestSchedule={jest.fn()} onDelete={jest.fn()} />);
    expect(screen.getByText("35%")).toBeInTheDocument();
  });

  it("calls onRequestSchedule when Schedule Charge is clicked", () => {
    const onSchedule = jest.fn();
    render(<VehicleCard vehicle={mockVehicle} onRequestSchedule={onSchedule} onDelete={jest.fn()} />);
    fireEvent.click(screen.getByText("Schedule Charge"));
    expect(onSchedule).toHaveBeenCalledWith(1);
  });

  it("calls onDelete when Remove is clicked", () => {
    const onDelete = jest.fn();
    render(<VehicleCard vehicle={mockVehicle} onRequestSchedule={jest.fn()} onDelete={onDelete} />);
    fireEvent.click(screen.getByText("Remove"));
    expect(onDelete).toHaveBeenCalledWith(1);
  });
});
