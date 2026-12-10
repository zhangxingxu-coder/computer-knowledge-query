import { RouterUtil, RouteName } from '../router/RouterConfig';
import { UserManagerList } from '../components/UserManagerList';
import { EmptyState } from '../components/EmptyState';
import { UserManagerViewModel } from '../viewmodels/UserManagerViewModel';
import { UserDTO } from '../models/UserDTO';

/**
 * 用户管理页
 * UserManagerList + RoleBadge
 * 调用 API-27 GET /api/v1/admin/users、API-28 POST /api/v1/admin/users、API-29 PATCH /api/v1/admin/users/{userId}/status
 * FR-05.2 角色权限控制
 *
 * S.INPUT.01 修复：禁止硬编码弱密码 'password123'，
 * 实现用户创建表单（用户名、密码、角色输入字段）+ 密码强度校验。
 */
@Entry
@Component
export struct UserManagerPage {
  @State vm: UserManagerViewModel = new UserManagerViewModel();
  // S.INPUT.01 修复：用户创建表单状态
  @State showCreateForm: boolean = false;
  @State newUsername: string = '';
  @State newPassword: string = '';
  @State newRole: string = 'learner';
  @State formError: string = '';

  aboutToAppear(): void {
    this.vm.loadUsers();
  }

  /**
   * S.INPUT.01 修复：密码强度校验
   * 要求：长度≥8、含大写字母、小写字母、数字、特殊字符
   */
  private validatePassword(password: string): string {
    if (password.length < 8) {
      return '密码长度至少 8 位';
    }
    if (!/[A-Z]/.test(password)) {
      return '密码需包含大写字母';
    }
    if (!/[a-z]/.test(password)) {
      return '密码需包含小写字母';
    }
    if (!/[0-9]/.test(password)) {
      return '密码需包含数字';
    }
    if (!/[^A-Za-z0-9]/.test(password)) {
      return '密码需包含特殊字符';
    }
    return '';
  }

  /**
   * S.INPUT.01 修复：提交用户创建表单，校验后调用 ViewModel
   */
  private submitCreateUser(): void {
    this.formError = '';
    const username: string = this.newUsername.trim();
    if (username.length === 0) {
      this.formError = '用户名不能为空';
      return;
    }
    const pwdError: string = this.validatePassword(this.newPassword);
    if (pwdError.length > 0) {
      this.formError = pwdError;
      return;
    }
    this.vm.createUser(username, this.newPassword, this.newRole).then(() => {
      if (this.vm.error === null) {
        // 创建成功后清空表单
        this.newUsername = '';
        this.newPassword = '';
        this.newRole = 'learner';
        this.showCreateForm = false;
      }
    });
  }

  build() {
    Column() {
      // 顶部导航
      Row() {
        Text('←')
          .fontSize(22)
          .onClick(() => {
            RouterUtil.pop();
          })
        Text('用户管理')
          .fontSize(18)
          .fontWeight(FontWeight.Medium)
          .margin({ left: 12 })
        Blank()
        Text('+ 创建')
          .fontSize(14)
          .fontColor($r('app.color.primary_color'))
          .onClick(() => {
            // S.INPUT.01 修复：切换表单显示，禁止硬编码密码
            this.showCreateForm = !this.showCreateForm;
          })
      }
      .width('100%')
      .height(56)
      .padding({ left: 16, right: 16 })

      // S.INPUT.01 修复：用户创建表单
      if (this.showCreateForm) {
        Column() {
          Text('创建用户')
            .fontSize(16)
            .fontWeight(FontWeight.Medium)
            .margin({ bottom: 12 })

          TextInput({ placeholder: '用户名', text: this.newUsername })
            .width('100%')
            .height(44)
            .margin({ bottom: 8 })
            .onChange((value: string) => {
              this.newUsername = value;
            })

          TextInput({ placeholder: '密码（≥8位，含大小写、数字、特殊字符）', text: this.newPassword })
            .type(InputType.Password)
            .width('100%')
            .height(44)
            .margin({ bottom: 8 })
            .onChange((value: string) => {
              this.newPassword = value;
            })

          Row() {
            Text('角色')
              .fontSize(14)
              .margin({ right: 8 })
            Select([
              { value: 'learner' },
              { value: 'admin' }
            ])
              .selected(this.newRole === 'admin' ? 1 : 0)
              .value(this.newRole)
              .onSelect((index: number) => {
                this.newRole = index === 1 ? 'admin' : 'learner';
              })
          }
          .width('100%')
          .margin({ bottom: 8 })

          if (this.formError.length > 0) {
            Text(this.formError)
              .fontSize(12)
              .fontColor(Color.Red)
              .margin({ bottom: 8 })
          }

          Button('确认创建')
            .width('100%')
            .height(40)
            .onClick(() => {
              this.submitCreateUser();
            })
        }
        .width('100%')
        .padding(16)
        .margin({ top: 8, left: 12, right: 12 })
        .borderRadius(8)
        .backgroundColor($r('app.color.card_background'))
      }

      if (this.vm.error !== null) {
        EmptyState({ message: this.vm.error })
      } else if (this.vm.isLoading && this.vm.users.length === 0) {
        Column() {
          LoadingProgress()
            .width(40)
            .height(40)
        }
        .width('100%')
        .height('100%')
        .justifyContent(FlexAlign.Center)
      } else {
        UserManagerList({
          users: this.vm.users,
          onStatusToggle: (userId: string) => {
            this.vm.toggleUserStatus(userId);
          }
        })
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }
}