import { isIdDto } from 'features/common';

import {
    CreateModelDto,
    ModelDto,
    ModelReferenceDto,
} from 'features/domain/model';

export const modelsComparator = (a: ModelDto, b: ModelDto) =>
    a.name.localeCompare(b.name);

export const isNewModel = (
    model?: ModelReferenceDto,
): model is CreateModelDto => model !== undefined && !isIdDto(model);

export const toModelReferenceDto = (
    model: ModelReferenceDto,
): ModelReferenceDto =>
    isNewModel(model)
        ? {
              name: model.name,
              description: model.description,
              manufacturer: { id: model.manufacturer.id },
          }
        : { id: model.id };
