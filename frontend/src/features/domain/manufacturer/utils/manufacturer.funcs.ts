import { ManufacturerDto } from 'features/domain/manufacturer';

export const manufacturersComparator = (
    a: ManufacturerDto,
    b: ManufacturerDto,
) => a.name.localeCompare(b.name);
