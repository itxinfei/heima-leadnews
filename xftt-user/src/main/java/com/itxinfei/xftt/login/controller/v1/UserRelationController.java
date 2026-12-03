package com.itxinfei.xftt.login.controller.v1;

import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.user.dtos.CertificationDto;
import com.itxinfei.xftt.model.user.dtos.CollectionDto;
import com.itxinfei.xftt.model.user.dtos.ProfileDto;
import com.itxinfei.xftt.model.user.dtos.UserRelationDto;
import com.itxinfei.xftt.user.apis.UserRelationControllerApi;
import com.itxinfei.xftt.login.service.AppUserCenterService;
import com.itxinfei.xftt.login.service.AppUserRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user")
public class UserRelationController implements UserRelationControllerApi {

    @Autowired
    private AppUserRelationService appUserRelationService;

    @Autowired
    private AppUserCenterService appUserCenterService;

    @Override
    @PostMapping("/user_follow")
    public ResponseResult follow(@RequestBody UserRelationDto dto) {
        return appUserRelationService.follow(dto);
    }

    /** 关注列表分页（BE-F03，APP-F09） */
    @GetMapping("/follows")
    public ResponseResult follows(@RequestParam(required = false) Integer page,
                                  @RequestParam(required = false) Integer size) {
        return appUserCenterService.follows(page, size);
    }

    /** 粉丝列表分页（BE-F03，APP-F09） */
    @GetMapping("/fans")
    public ResponseResult fans(@RequestParam(required = false) Integer page,
                               @RequestParam(required = false) Integer size) {
        return appUserCenterService.fans(page, size);
    }

    /** 收藏文章分页（BE-F03，APP-F10） */
    @GetMapping("/collections")
    public ResponseResult collections(@RequestParam(required = false) Integer page,
                                      @RequestParam(required = false) Integer size) {
        return appUserCenterService.collections(page, size);
    }

    /** 收藏 / 取消收藏（APP-F10），operation：0 收藏，1 取消 */
    @PostMapping("/collection")
    public ResponseResult collection(@RequestBody CollectionDto dto) {
        return appUserCenterService.collection(dto);
    }

    /** 用户中心统计：关注数 / 粉丝数 / 收藏数（APP-F09） */
    @GetMapping("/user_center")
    public ResponseResult userCenter() {
        return appUserCenterService.userCenter();
    }

    /** 资料编辑：昵称/头像/性别（APP-F12） */
    @PostMapping("/profile")
    public ResponseResult updateProfile(@RequestBody ProfileDto dto) {
        return appUserCenterService.updateProfile(dto);
    }

    /** 实名认证提交（APP-F12）：提交后进入待审核，由 AD-F09 审核 */
    @PostMapping("/certification")
    public ResponseResult submitCertification(@RequestBody CertificationDto dto) {
        return appUserCenterService.submitCertification(dto);
    }
}
