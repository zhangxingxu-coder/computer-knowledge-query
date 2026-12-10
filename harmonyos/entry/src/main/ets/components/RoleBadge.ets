/**
 * 角色标识组件
 * 显示用户角色标识（FR-05.2）
 */
@ComponentV2
export struct RoleBadge {
  @Param role: string = '';

  build() {
    Text(this.getRoleLabel())
      .fontSize(10)
      .fontColor(Color.White)
      .backgroundColor(this.getRoleColor())
      .padding({ left: 6, right: 6, top: 2, bottom: 2 })
      .borderRadius(4)
  }

  private getRoleLabel(): string {
    switch (this.role) {
      case 'admin': return '管理员';
      case 'content_admin': return '内容管理员';
      case 'teacher': return '教师';
      case 'learner': return '学习者';
      default: return this.role;
    }
  }

  private getRoleColor(): string {
    switch (this.role) {
      case 'admin': return '#E84026';
      case 'content_admin': return '#FA9A3F';
      case 'teacher': return '#007DFF';
      case 'learner': return '#64BB5C';
      default: return '#999999';
    }
  }
}