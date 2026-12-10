import { UserDTO } from '../models/UserDTO';
import { RoleBadge } from './RoleBadge';

/**
 * 用户管理列表组件
 * 用户列表 + 启用/禁用操作（API-29）
 */
@ComponentV2
export struct UserManagerList {
  @Param users: UserDTO[] = [];
  @Event onStatusToggle: (userId: string) => void = () => {};

  build() {
    List({ space: 8 }) {
      ForEach(this.users, (user: UserDTO) => {
        ListItem() {
          Row() {
            Column() {
              Text(user.账号)
                .fontSize(15)
                .fontColor($r('app.color.text_primary'))
              Row() {
                RoleBadge({ role: user.角色 })
                Text(user.状态)
                  .fontSize(12)
                  .fontColor($r('app.color.text_secondary'))
                  .margin({ left: 8 })
              }
              .margin({ top: 4 })
            }
            .layoutWeight(1)

            Button(user.状态 === '启用' ? '禁用' : '启用')
              .height(36)
              .fontSize(12)
              .onClick(() => {
                this.onStatusToggle(user.用户标识);
              })
          }
          .width('100%')
          .padding(12)
          .backgroundColor($r('app.color.card_background'))
          .borderRadius(8)
        }
      }, (user: UserDTO) => user.用户标识)
    }
    .width('100%')
    .layoutWeight(1)
  }
}