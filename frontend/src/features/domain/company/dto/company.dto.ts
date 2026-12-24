export interface CompanyDto {
    id: number;
    name: string;
    description?: string;
    address: string;
    registrationNumber?: string;
    deleted: boolean;
}
