import type { MergePatch, MergePatchValue } from '../types/MergePatch';

type JsonObject = Record<string, unknown>;

const UNCHANGED = Symbol('unchanged');

function isJsonObject(value: unknown): value is JsonObject {
  return typeof value === 'object' && value !== null && !Array.isArray(value);
}

function isEmptyValue(value: unknown): boolean {
  if (value === null || value === undefined || value === '') {
    return true;
  }
  if (Array.isArray(value)) {
    return value.length === 0;
  }
  return isJsonObject(value) && Object.keys(withoutEmptyFields(value)).length === 0;
}

function cleanValue(value: unknown): unknown {
  if (Array.isArray(value)) {
    return value.map(cleanValue).filter((item) => !isEmptyValue(item));
  }
  return isJsonObject(value) ? withoutEmptyFields(value) : value;
}

export function withoutEmptyFields(body: JsonObject): JsonObject {
  const cleaned = Object.entries(body).map(([field, value]) => [field, cleanValue(value)] as const);
  return Object.fromEntries(cleaned.filter(([, value]) => !isEmptyValue(value)));
}

function isEqual(first: unknown, second: unknown): boolean {
  if (Array.isArray(first) && Array.isArray(second)) {
    return first.length === second.length && first.every((item, index) => isEqual(item, second[index]));
  }
  if (isJsonObject(first) && isJsonObject(second)) {
    const fields = Object.keys(first);
    return fields.length === Object.keys(second).length && fields.every((field) => isEqual(first[field], second[field]));
  }
  return first === second;
}

function objectChange(before: unknown, after: JsonObject): MergePatch | typeof UNCHANGED {
  const nested = toMergePatch(isJsonObject(before) ? before : {}, after);
  return Object.keys(nested).length === 0 ? UNCHANGED : nested;
}

function changeFor(before: unknown, after: unknown): MergePatchValue | typeof UNCHANGED {
  const cleanBefore = cleanValue(before);
  const cleanAfter = cleanValue(after);
  if (isEmptyValue(cleanAfter)) {
    return isEmptyValue(cleanBefore) ? UNCHANGED : null;
  }
  if (isJsonObject(cleanAfter)) {
    return objectChange(cleanBefore, cleanAfter);
  }
  return isEqual(cleanBefore, cleanAfter) ? UNCHANGED : (cleanAfter as MergePatchValue);
}

export function toMergePatch(original: JsonObject, edited: JsonObject): MergePatch {
  const fields = new Set([...Object.keys(original), ...Object.keys(edited)]);
  const patch: MergePatch = {};
  fields.forEach((field) => {
    const change = changeFor(original[field], edited[field]);
    if (change !== UNCHANGED) {
      patch[field] = change;
    }
  });
  return patch;
}
