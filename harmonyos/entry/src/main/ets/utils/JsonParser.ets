/**
 * JSON 解析工具
 * 按后端 @JsonProperty 中文字段名映射到本地模型，零转换损耗
 * 泛型约束编译期类型检查，禁止 any（design.md §7.4.2）
 */
export class JsonParser {
  /**
   * 将 JSON 字符串解析为指定类型
   * @param json JSON 字符串
   * @returns 解析后的对象
   */
  static parse<T>(json: string): T {
    if (json.length === 0) {
      return {} as T;
    }
    return JSON.parse(json) as T;
  }

  /**
   * 将 JSON 对象转换为目标类型
   * @param obj JSON 对象
   */
  static fromObject<T>(obj: Object): T {
    return obj as T;
  }

  /**
   * 安全获取字符串字段值
   */
  static getString(obj: Record<string, Object>, key: string, defaultValue: string = ''): string {
    const value: Object | undefined = obj[key];
    if (typeof value === 'string') {
      return value;
    }
    return defaultValue;
  }

  /**
   * 安全获取数字字段值
   */
  static getNumber(obj: Record<string, Object>, key: string, defaultValue: number = 0): number {
    const value: Object | undefined = obj[key];
    if (typeof value === 'number') {
      return value;
    }
    return defaultValue;
  }

  /**
   * 安全获取布尔字段值
   */
  static getBoolean(obj: Record<string, Object>, key: string, defaultValue: boolean = false): boolean {
    const value: Object | undefined = obj[key];
    if (typeof value === 'boolean') {
      return value;
    }
    return defaultValue;
  }

  /**
   * 安全获取字符串数组字段值
   */
  static getStringArray(obj: Record<string, Object>, key: string): string[] {
    const value: Object | undefined = obj[key];
    if (Array.isArray(value)) {
      return value as string[];
    }
    return [];
  }

  /**
   * 安全获取对象数组字段值
   */
  static getObjectArray(obj: Record<string, Object>, key: string): Object[] {
    const value: Object | undefined = obj[key];
    if (Array.isArray(value)) {
      return value as Object[];
    }
    return [];
  }

  /**
   * 安全获取可空字符串字段值
   */
  static getNullableString(obj: Record<string, Object>, key: string): string | null {
    const value: Object | undefined = obj[key];
    if (typeof value === 'string') {
      return value;
    }
    return null;
  }
}