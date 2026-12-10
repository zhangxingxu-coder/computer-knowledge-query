import { describe, it, expect } from '@ohos/hypium';
import domainViewModelTest from './DomainViewModel.test';
import courseViewModelTest from './CourseViewModel.test';
import bookViewModelTest from './BookViewModel.test';
import searchViewModelTest from './SearchViewModel.test';
import authViewModelTest from './AuthViewModel.test';
import contentAdminViewModelTest from './ContentAdminViewModel.test';
import domainRepositoryTest from './DomainRepository.test';
import courseRepositoryTest from './CourseRepository.test';
import bookRepositoryTest from './BookRepository.test';
import searchRepositoryTest from './SearchRepository.test';
import authRepositoryTest from './AuthRepository.test';
import contentAdminRepositoryTest from './ContentAdminRepository.test';
import retryHandlerTest from './RetryHandler.test';
import errorHandlerTest from './ErrorHandler.test';
import jsonParserTest from './JsonParser.test';
import modelFieldTest from './ModelField.test';
import offlineCacheTest from './OfflineCache.test';

/**
 * hypium 单元测试入口（HM-T-046~048）
 * 汇总所有 test 目录下的测试函数
 */
export default function testsuite(): void {
  describe('MobileAppUnitTestSuite', () => {
    // ViewModel 测试
    domainViewModelTest();
    courseViewModelTest();
    bookViewModelTest();
    searchViewModelTest();
    authViewModelTest();
    contentAdminViewModelTest();

    // Repository 测试
    domainRepositoryTest();
    courseRepositoryTest();
    bookRepositoryTest();
    searchRepositoryTest();
    authRepositoryTest();
    contentAdminRepositoryTest();

    // 服务层/工具测试
    retryHandlerTest();
    errorHandlerTest();
    jsonParserTest();
    modelFieldTest();
    offlineCacheTest();
  });
}