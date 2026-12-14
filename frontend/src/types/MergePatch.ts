export type MergePatchValue = string | number | boolean | null | MergePatchValue[] | MergePatch;

export type MergePatch = { [field: string]: MergePatchValue };
