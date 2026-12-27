# [1.22.0-rc.15](https://github.com/mpeki/dod/compare/v1.22.0-rc.14...v1.22.0-rc.15) (2026-12-27)


### Features

* **DOD-758:** add missing armor and localized names ([29e5c81](https://github.com/mpeki/dod/commit/29e5c8133825017deef62917fa85e4eadea3379e))

# [1.22.0-rc.14](https://github.com/mpeki/dod/compare/v1.22.0-rc.13...v1.22.0-rc.14) (2026-12-27)


### Features

* **DOD-756:** add missing rulebook weapons and localized names ([9cf1b4a](https://github.com/mpeki/dod/commit/9cf1b4ac6a1463325abe452ba0174e964c467fcd))

# [1.22.0-rc.13](https://github.com/mpeki/dod/compare/v1.22.0-rc.12...v1.22.0-rc.13) (2026-12-27)


### Bug Fixes

* **DOD-752:** order backend Sonar resolution after Asciidoctor ([e3e940f](https://github.com/mpeki/dod/commit/e3e940fbc14bf80c7517e323f5af89760d33db99))

# [1.22.0-rc.12](https://github.com/mpeki/dod/compare/v1.22.0-rc.11...v1.22.0-rc.12) (2026-12-27)


### Bug Fixes

* **DOD-752:** check local Sonar credentials before backend tests ([39a1b60](https://github.com/mpeki/dod/commit/39a1b60cd8fffa7ac4dfa5dd6a10134d2fe0abc3))
* **DOD-752:** order backend Sonar resolution after Asciidoctor ([a554d59](https://github.com/mpeki/dod/commit/a554d59836ea23d99218b5a516b84e765a6777da))


### Features

* **DOD-752:** allow all active chars got buy ([1aafa1f](https://github.com/mpeki/dod/commit/1aafa1fce86f80eb1786eb7c675d9e85d6676d4e))
* **DOD-752:** also allow INCAPACITATED characters to do item actions ([9e14ebb](https://github.com/mpeki/dod/commit/9e14ebbe9b4d45aae37a3d33d1d7a699d17ea4f4))
* **DOD-752:** compact inventory actions and remove menu button outline ([9c2754a](https://github.com/mpeki/dod/commit/9c2754ac7dd6271e6da69f92d41e3f3059ab87f8))
* **DOD-752:** docs update ([e0436fd](https://github.com/mpeki/dod/commit/e0436fde92b0e6cce77363d4fef4d6aa6b05542e))
* **DOD-752:** export SonarCloud analysis to a local HTML report ([750031f](https://github.com/mpeki/dod/commit/750031f93bfd2085b0f1a2ab6d94357c31159b86))
* **DOD-752:** implement potion consumption and dropping inventory items ([a06ea94](https://github.com/mpeki/dod/commit/a06ea949e83371ff76bbe85f8546dca2e6fbd046))
* **DOD-752:** plan inventory actions and potion healing ([19df9eb](https://github.com/mpeki/dod/commit/19df9eb70a4874afeca02dfffe65ba7048bce32d))
* **DOD-752:** recheck character state after potion healing ([afdcdb5](https://github.com/mpeki/dod/commit/afdcdb59a92aa1ce2106c575ab47bcbcdb0e39d2))
* **DOD-752:** restrict actions to ready characters and defer targeted healing ([580f844](https://github.com/mpeki/dod/commit/580f844d6316ba1bbed40f74cfd48c4f3e6adbe0))
* **DOD-752:** reuse BuyItem for the Alchemist and move image left ([70ebad0](https://github.com/mpeki/dod/commit/70ebad062ee6a0680b0651d7efe52563a92e7fe3))
* **DOD-752:** scaffold character inventory actions and item menu ([bbf609a](https://github.com/mpeki/dod/commit/bbf609a8544e1fd9d5d2144ab10324323d362836))

# [1.22.0-rc.11](https://github.com/mpeki/dod/compare/v1.22.0-rc.10...v1.22.0-rc.11) (2026-12-23)


### Features

* **DOD-750:** implement shared Alchemist inventory and potion purchases ([350e6cf](https://github.com/mpeki/dod/commit/350e6cf4ba0e7abcb18bf43081cf3834f4e54077))
* **DOD-750:** isolate Alchemist startup and repair backend regression tests ([3eae1fc](https://github.com/mpeki/dod/commit/3eae1fc7450e802ba1a6dd16aade949ed896cbe4))
* **DOD-750:** scaffold the town Alchemist and shared potion trades ([9612023](https://github.com/mpeki/dod/commit/96120230fce437eacd85569de835e5f075d58389))
* **DOD-750:** show inventory quantities and total stack weights ([6813d12](https://github.com/mpeki/dod/commit/6813d126e2229d918689a7c0c6b217f02ee105ec))

# [1.22.0-rc.10](https://github.com/mpeki/dod/compare/v1.22.0-rc.9...v1.22.0-rc.10) (2026-12-23)


### Bug Fixes

* match Barracks cards to existing image menus ([9c138d9](https://github.com/mpeki/dod/commit/9c138d9c7855e8485c67feb7af66cedbb7e7858c))

# [1.22.0-rc.9](https://github.com/mpeki/dod/compare/v1.22.0-rc.8...v1.22.0-rc.9) (2026-12-23)


### Bug Fixes

* prevent character overview crash with more than ten characters ([1f68cd4](https://github.com/mpeki/dod/commit/1f68cd4ad7c01150a4d50e9d131b2ea791722a86))
* **security:** bump org.sonarqube from 7.2.2.6593 to 7.6.0.18749 ([3cc2e02](https://github.com/mpeki/dod/commit/3cc2e021d3f8ae56c940fc9c3dc36c0efd8e2c28))
* **security:** bump org.springframework.boot from 4.2.0 to 4.2.1 ([eb53cb4](https://github.com/mpeki/dod/commit/eb53cb4950e57a5d773422fe1584d3d6c14a7736))
* **security:** bump org.springframework.retry:spring-retry ([91b15f2](https://github.com/mpeki/dod/commit/91b15f2cb6c552f9f9826b2cf1b798c6822acac2))


### Features

* add Barracks navigation and locations ([#734](https://github.com/mpeki/dod/issues/734)) ([c4e6a15](https://github.com/mpeki/dod/commit/c4e6a15c5c36a8dcdb201fc95a12a03c400a3e68))
* **DOD-737:** complete the test character and remove duplicate spring-retry catalog entry blocking CI ([d1d68fc](https://github.com/mpeki/dod/commit/d1d68fcb9469d6d74a4924481ec38b6d587d9670))
* **DOD-737:** show current and maximum total HP after duels ([16f5e55](https://github.com/mpeki/dod/commit/16f5e55a962c98a76a53fa634bc76137d681cd8b))

## [1.21.8](https://github.com/mpeki/dod/compare/v1.21.7...v1.21.8) (2026-12-22)


### Bug Fixes

* **security:** bump org.springframework.boot from 4.2.0 to 4.2.1 ([eb53cb4](https://github.com/mpeki/dod/commit/eb53cb4950e57a5d773422fe1584d3d6c14a7736))

## [1.21.7](https://github.com/mpeki/dod/compare/v1.21.6...v1.21.7) (2026-12-22)


### Bug Fixes

* **security:** bump org.sonarqube from 7.2.2.6593 to 7.6.0.18749 ([3cc2e02](https://github.com/mpeki/dod/commit/3cc2e021d3f8ae56c940fc9c3dc36c0efd8e2c28))
* **security:** bump org.springframework.retry:spring-retry ([91b15f2](https://github.com/mpeki/dod/commit/91b15f2cb6c552f9f9826b2cf1b798c6822acac2))

## [1.21.6](https://github.com/mpeki/dod/compare/v1.21.5...v1.21.6) (2026-12-21)


### Bug Fixes

* **security:** bump commons-io:commons-io from 2.21.0 to 2.22.0 ([2c8fc76](https://github.com/mpeki/dod/commit/2c8fc76663c8204e3d658f94b2f3a3114c861244))

## [1.21.5](https://github.com/mpeki/dod/compare/v1.21.4...v1.21.5) (2026-12-21)


### Bug Fixes

* **security:** bump org.modelmapper:modelmapper from 3.2.6 to 3.2.8 ([0023fd3](https://github.com/mpeki/dod/commit/0023fd3ac154e92864be0fca6dff4981bd965b08))

# [1.22.0-rc.2](https://github.com/mpeki/dod/compare/v1.22.0-rc.1...v1.22.0-rc.2) (2026-12-18)


### Bug Fixes

* **security:** bump org.projectlombok:lombok from 1.18.42 to 1.18.48 ([b0f6f89](https://github.com/mpeki/dod/commit/b0f6f89ab81fb8d0e09a5118beca456d21e160ad))
* **security:** bump selenium from 4.40.0 to 4.55.0 ([0faecf7](https://github.com/mpeki/dod/commit/0faecf7e68cefea27a8dddeb6339dff6a4ca25cf))

## [1.21.4](https://github.com/mpeki/dod/compare/v1.21.3...v1.21.4) (2026-12-21)


### Bug Fixes

* **security:** bump org.droolsassert:droolsassert from 3.4.2 to 3.4.4 ([2e5391d](https://github.com/mpeki/dod/commit/2e5391d49ac70e85e9a5d2b837223082a30434d7))

## [1.21.3](https://github.com/mpeki/dod/compare/v1.21.2...v1.21.3) (2026-12-18)


### Bug Fixes

* **security:** bump com.mysql:mysql-connector-j from 9.6.0 to 26.10.0 ([b02ef1d](https://github.com/mpeki/dod/commit/b02ef1d09b78a12a8c017d05aa66fa4c8660c4ac))

## [1.21.2](https://github.com/mpeki/dod/compare/v1.21.1...v1.21.2) (2026-12-18)


### Bug Fixes

* **security:** bump org.modelmapper:modelmapper from 3.2.6 to 3.2.8 ([0023fd3](https://github.com/mpeki/dod/commit/0023fd3ac154e92864be0fca6dff4981bd965b08))

# [1.22.0-rc.2](https://github.com/mpeki/dod/compare/v1.22.0-rc.1...v1.22.0-rc.2) (2026-12-18)


### Bug Fixes

* **DOD-713:** realign UI elements ([6c05f3c](https://github.com/mpeki/dod/commit/6c05f3c9596cc980ff1b270e12fbdad3b05b8c11))
* **DOD-713:** translate weapon names and stabilize Selenium weapon sales and startup ([54dbf3b](https://github.com/mpeki/dod/commit/54dbf3ba261a3b6fa1ca7585ee340d64366feb6a))

# [1.22.0-rc.1](https://github.com/mpeki/dod/compare/v1.21.0...v1.22.0-rc.1) (2026-12-17)


### Features

* **DOD-715:** Added combat navigation ([063f9ee](https://github.com/mpeki/dod/commit/063f9ee0115d3cb12ef6a426743406af7b85d553))
* **DOD-715:** first implementation of duels ([33ac76d](https://github.com/mpeki/dod/commit/33ac76d846cf685ecd2ac571d42883b6c09de561))

## [1.21.1](https://github.com/mpeki/dod/compare/v1.21.0...v1.21.1) (2026-12-18)


### Bug Fixes

* **security:** bump com.gorylenko.gradle-git-properties ([8b0e4e0](https://github.com/mpeki/dod/commit/8b0e4e03897614a2370d600bd6210d980c5cbb92))
* **security:** bump junit from 6.0.2 to 6.1.3 ([c6b6b8f](https://github.com/mpeki/dod/commit/c6b6b8fb7d182d646d709f9d7941a80cb76d5a49))

# [1.21.0](https://github.com/mpeki/dod/compare/v1.20.61...v1.21.0) (2026-12-17)


### Bug Fixes

* **DOD-581:** fixed sonar blockers ([48cb085](https://github.com/mpeki/dod/commit/48cb0853c730e1686cf5ba66c05da964485e75a1))
* **security:** fix build ([d60f352](https://github.com/mpeki/dod/commit/d60f35283ae237933f53dbf1d21bd32d8075d22a))
* **security:** new keycloak baseline ([7cef877](https://github.com/mpeki/dod/commit/7cef877f25b9cd53551aacafd1f2b86e7e971113))
* **security:** update github build action ([6fd58f9](https://github.com/mpeki/dod/commit/6fd58f90350ee0b79f25247984c4b64902c19d77))
* **security:** update ui dependencies ([d1bb2d4](https://github.com/mpeki/dod/commit/d1bb2d45524a85c6c65ec3b03224aa07ee9ed49d))
* **security:** updated gradle and java ([8b4302d](https://github.com/mpeki/dod/commit/8b4302dfd973f9eafec68b456626d8b0bf4f7bea))
* **security:** updated Nginx ([e85a96c](https://github.com/mpeki/dod/commit/e85a96c7212e56c13f939916f7c07ca34c922b0c))
* **security:** updated release packages ([dd00ea3](https://github.com/mpeki/dod/commit/dd00ea393189ae00df84cc692a868c0f18eaaf6c))
* **security:** upgrade Keycloak to 26.8.3 and remove unused Java clients ([bf93783](https://github.com/mpeki/dod/commit/bf937837d221370531abb2d5282696b82ca61bb3))


### Features

* **DOD-581:** Implement body-part-based auto-combat ([0da2294](https://github.com/mpeki/dod/commit/0da229447ffb4bd1bd50c7e4a7b0666f69086bf4))
* **DOD-581:** version updates: ([d1b953b](https://github.com/mpeki/dod/commit/d1b953bdf31156ebf7fb986dff4024b5e715b33a))

# [1.21.0-rc.2](https://github.com/mpeki/dod/compare/v1.21.0-rc.1...v1.21.0-rc.2) (2026-12-17)


### Bug Fixes

* **security:** updated release packages ([dd00ea3](https://github.com/mpeki/dod/commit/dd00ea393189ae00df84cc692a868c0f18eaaf6c))

# [1.21.0-rc.1](https://github.com/mpeki/dod/compare/v1.20.62-rc.1...v1.21.0-rc.1) (2026-12-17)


### Bug Fixes

* **DOD-581:** fixed sonar blockers ([48cb085](https://github.com/mpeki/dod/commit/48cb0853c730e1686cf5ba66c05da964485e75a1))


### Features

* **DOD-581:** Implement body-part-based auto-combat ([0da2294](https://github.com/mpeki/dod/commit/0da229447ffb4bd1bd50c7e4a7b0666f69086bf4))
* **DOD-581:** version updates: ([d1b953b](https://github.com/mpeki/dod/commit/d1b953bdf31156ebf7fb986dff4024b5e715b33a))

## [1.20.62-rc.1](https://github.com/mpeki/dod/compare/v1.20.61...v1.20.62-rc.1) (2026-12-17)


### Bug Fixes

* **security:** fix build ([d60f352](https://github.com/mpeki/dod/commit/d60f35283ae237933f53dbf1d21bd32d8075d22a))
* **security:** new keycloak baseline ([7cef877](https://github.com/mpeki/dod/commit/7cef877f25b9cd53551aacafd1f2b86e7e971113))
* **security:** update github build action ([6fd58f9](https://github.com/mpeki/dod/commit/6fd58f90350ee0b79f25247984c4b64902c19d77))
* **security:** update ui dependencies ([d1bb2d4](https://github.com/mpeki/dod/commit/d1bb2d45524a85c6c65ec3b03224aa07ee9ed49d))
* **security:** updated gradle and java ([8b4302d](https://github.com/mpeki/dod/commit/8b4302dfd973f9eafec68b456626d8b0bf4f7bea))
* **security:** updated Nginx ([e85a96c](https://github.com/mpeki/dod/commit/e85a96c7212e56c13f939916f7c07ca34c922b0c))
* **security:** upgrade Keycloak to 26.8.3 and remove unused Java clients ([bf93783](https://github.com/mpeki/dod/commit/bf937837d221370531abb2d5282696b82ca61bb3))

## [1.20.61](https://github.com/mpeki/dod/compare/v1.20.60...v1.20.61) (2026-02-10)


### Bug Fixes

* **security:** bump com.google.cloud.tools.jib from 3.5.1 to 3.5.3 ([3a9505f](https://github.com/mpeki/dod/commit/3a9505fd5a8b49fa032461b0ae135b53661ddffd))
* **security:** bump org.modelmapper:modelmapper from 3.2.5 to 3.2.6 ([6bf6fd9](https://github.com/mpeki/dod/commit/6bf6fd99169385ad67ab8451ab05f83ba0876b3f))

## [1.20.60](https://github.com/mpeki/dod/compare/v1.20.59...v1.20.60) (2026-02-09)


### Bug Fixes

* **security:** bump org.keycloak:keycloak-admin-client ([1c2bbb4](https://github.com/mpeki/dod/commit/1c2bbb45550057cdd37bd2b51771ea8c1daded94))
* **security:** bump org.openrewrite.rewrite from 7.20.0 to 7.25.0 ([5c76ab8](https://github.com/mpeki/dod/commit/5c76ab86b999d7ed3edce9dca27cffff1a11420e))
* **security:** bump org.sonarqube from 7.0.1.6134 to 7.2.2.6593 ([eabc3b5](https://github.com/mpeki/dod/commit/eabc3b57acb7f39be2da81e6474208bd73249e97))

## [1.20.59](https://github.com/mpeki/dod/compare/v1.20.58...v1.20.59) (2026-02-09)


### Bug Fixes

* **security:** bump com.gorylenko.gradle-git-properties ([8582e80](https://github.com/mpeki/dod/commit/8582e804c3440e9f7d6c34178df2bd86d53da2f1))

## [1.20.58](https://github.com/mpeki/dod/compare/v1.20.57...v1.20.58) (2026-02-06)


### Bug Fixes

* **security:** bump com.mysql:mysql-connector-j from 9.5.0 to 9.6.0 ([8eda615](https://github.com/mpeki/dod/commit/8eda615b7fd7c6aee2018d7984ac919fc44f15a8))

## [1.20.57](https://github.com/mpeki/dod/compare/v1.20.56...v1.20.57) (2026-02-06)


### Bug Fixes

* **security:** bump org.junit:junit-bom from 6.0.1 to 6.0.2 ([286eb02](https://github.com/mpeki/dod/commit/286eb02d00172d719ddbcc8fbad24ea8dc5e9c15))

## [1.20.56](https://github.com/mpeki/dod/compare/v1.20.55...v1.20.56) (2026-02-03)


### Bug Fixes

* **security:** bump org.seleniumhq.selenium:selenium-grid ([8606dc2](https://github.com/mpeki/dod/commit/8606dc2c93069532eb89420ba0a8dd914a8240f6))

## [1.20.55](https://github.com/mpeki/dod/compare/v1.20.54...v1.20.55) (2026-02-03)


### Bug Fixes

* **security:** bump io.hypersistence:hypersistence-utils-hibernate-63 ([b826989](https://github.com/mpeki/dod/commit/b826989ab10cf13442cabf1e569a481ed49a0fac))

## [1.20.54](https://github.com/mpeki/dod/compare/v1.20.53...v1.20.54) (2026-02-03)


### Bug Fixes

* **security:** bump com.google.cloud.tools.jib from 3.5.0 to 3.5.1 ([be6a647](https://github.com/mpeki/dod/commit/be6a647e755a21dd7884e1b8b071e59b4b5e3389))
* **security:** bump com.gorylenko.gradle-git-properties ([545c494](https://github.com/mpeki/dod/commit/545c49467bd897c5756e417a77ab83805b2220da))

## [1.20.53](https://github.com/mpeki/dod/compare/v1.20.52...v1.20.53) (2025-12-11)


### Bug Fixes

* **security:** bump com.google.cloud.tools.jib from 3.4.5 to 3.5.0 ([4add764](https://github.com/mpeki/dod/commit/4add764c86eb6622d622babdc65cb352816345f7))
* **security:** bump commons-io:commons-io from 2.20.0 to 2.21.0 ([b6bdce3](https://github.com/mpeki/dod/commit/b6bdce3498eba08615d4334dc953ef5da1bc9c01))
* **security:** bump io.moderne.recipe:rewrite-spring ([acf0e00](https://github.com/mpeki/dod/commit/acf0e00fffe06096a7568e3d4ddfded5a1193c16))
* **security:** bump org.openrewrite.rewrite from 7.19.0 to 7.20.0 ([423eae2](https://github.com/mpeki/dod/commit/423eae287a12eb35d7318dc10b260d0cfeb75bf3))

## [1.20.52](https://github.com/mpeki/dod/compare/v1.20.51...v1.20.52) (2025-11-14)


### Bug Fixes

* **security:** bump org.keycloak:keycloak-core from 26.4.2 to 26.4.4 ([f22647a](https://github.com/mpeki/dod/commit/f22647a6e1ec1de545e32364e0d05e9b26932b4c))

## [1.20.51](https://github.com/mpeki/dod/compare/v1.20.50...v1.20.51) (2025-11-14)


### Bug Fixes

* **security:** bump io.hypersistence:hypersistence-utils-hibernate-63 ([b9db544](https://github.com/mpeki/dod/commit/b9db544d1789b3e8acf2bc77c254217906385539))

## [1.20.50](https://github.com/mpeki/dod/compare/v1.20.49...v1.20.50) (2025-11-03)


### Bug Fixes

* **security:** bump org.junit.jupiter:junit-jupiter from 6.0.0 to 6.0.1 ([bc1bcdc](https://github.com/mpeki/dod/commit/bc1bcdc51038cea678a181c658a8ed3ef23cc991))

## [1.20.49](https://github.com/mpeki/dod/compare/v1.20.48...v1.20.49) (2025-11-03)


### Bug Fixes

* **security:** bump org.junit:junit-bom from 6.0.0 to 6.0.1 ([e1bf78f](https://github.com/mpeki/dod/commit/e1bf78f67844bb150949a05354f2b7ed96fa6610))

## [1.20.48](https://github.com/mpeki/dod/compare/v1.20.47...v1.20.48) (2025-10-31)


### Bug Fixes

* **security:** bump io.moderne.recipe:rewrite-spring ([5a04598](https://github.com/mpeki/dod/commit/5a04598aa3516feb9efa71440a6ba2d563dc4d88))

## [1.20.47](https://github.com/mpeki/dod/compare/v1.20.46...v1.20.47) (2025-10-31)


### Bug Fixes

* **security:** bump com.bmuschko.docker-remote-api from 9.4.0 to 10.0.0 ([9478a9f](https://github.com/mpeki/dod/commit/9478a9fb8678da4aa26d7949b4b3fa4bbffa5de5))

## [1.20.46](https://github.com/mpeki/dod/compare/v1.20.45...v1.20.46) (2025-10-29)


### Bug Fixes

* **security:** bump org.keycloak:keycloak-core from 26.3.4 to 26.4.2 ([c7508e4](https://github.com/mpeki/dod/commit/c7508e49959dd37d1377ba270674498739657e66))

## [1.20.45](https://github.com/mpeki/dod/compare/v1.20.44...v1.20.45) (2025-10-29)


### Bug Fixes

* **security:** bump com.mysql:mysql-connector-j from 9.4.0 to 9.5.0 ([6c75d39](https://github.com/mpeki/dod/commit/6c75d390dc668ab82c6b96128780a83cbcbb5703))

## [1.20.44](https://github.com/mpeki/dod/compare/v1.20.43...v1.20.44) (2025-10-28)


### Bug Fixes

* **security:** bump org.openrewrite.rewrite from 7.16.0 to 7.19.0 ([f434c42](https://github.com/mpeki/dod/commit/f434c424557dc317aa36eebd146bc2e376b5f4d8))
* **security:** bump org.seleniumhq.selenium:selenium-grid ([358b88a](https://github.com/mpeki/dod/commit/358b88a6f5fe0f389e09f4dd7199bfe48586af62))

## [1.20.43](https://github.com/mpeki/dod/compare/v1.20.42...v1.20.43) (2025-10-27)


### Bug Fixes

* **security:** bump org.sonarqube from 6.3.1.5724 to 7.0.1.6134 ([aa4b0b8](https://github.com/mpeki/dod/commit/aa4b0b833d92d95ad1c00e9742ab1238cfb21683))

## [1.20.42](https://github.com/mpeki/dod/compare/v1.20.41...v1.20.42) (2025-10-27)


### Bug Fixes

* **security:** bump org.junit:junit-bom from 5.13.4 to 6.0.0 ([c00bfcd](https://github.com/mpeki/dod/commit/c00bfcda841fab141419855b3a2571b42df7ac4b))

## [1.20.41](https://github.com/mpeki/dod/compare/v1.20.40...v1.20.41) (2025-10-24)


### Bug Fixes

* **security:** bump org.keycloak:keycloak-admin-client ([1c86208](https://github.com/mpeki/dod/commit/1c8620846a611d99da1f24fbc9bdd7a040024bf7))
* **security:** bump org.springframework.boot from 3.5.6 to 3.5.7 ([de27c6a](https://github.com/mpeki/dod/commit/de27c6a1d53dab89ecb8542e5db5897d5ebcbbce))

## [1.20.40](https://github.com/mpeki/dod/compare/v1.20.39...v1.20.40) (2025-10-23)


### Bug Fixes

* **security:** bump org.seleniumhq.selenium:selenium-java ([5080294](https://github.com/mpeki/dod/commit/5080294424fe41cd75958bb1764cb9e722404884))

## [1.20.39](https://github.com/mpeki/dod/compare/v1.20.38...v1.20.39) (2025-10-23)


### Bug Fixes

* **security:** bump org.junit.jupiter:junit-jupiter from 5.13.4 to 6.0.0 ([afd4651](https://github.com/mpeki/dod/commit/afd46517f00e965df17fb9d06bf08ab3c4157b7b))

## [1.20.38](https://github.com/mpeki/dod/compare/v1.20.37...v1.20.38) (2025-10-23)


### Bug Fixes

* **security:** bump org.modelmapper:modelmapper from 3.2.4 to 3.2.5 ([2aeb106](https://github.com/mpeki/dod/commit/2aeb106e5efe8718b51b55dedf2d782c4b462dec))

## [1.20.37](https://github.com/mpeki/dod/compare/v1.20.36...v1.20.37) (2025-10-03)


### Bug Fixes

* **security:** bump com.google.guava:guava from 33.4.7-jre to 33.5.0-jre ([7784c21](https://github.com/mpeki/dod/commit/7784c2134e80ae955bac9640faed6c9965460b02))

## [1.20.36](https://github.com/mpeki/dod/compare/v1.20.35...v1.20.36) (2025-10-03)


### Bug Fixes

* **security:** bump org.projectlombok:lombok from 1.18.40 to 1.18.42 ([3661e67](https://github.com/mpeki/dod/commit/3661e67c3d3e801caf36e4bba5c5ed2e5ae5c692))

## [1.20.35](https://github.com/mpeki/dod/compare/v1.20.34...v1.20.35) (2025-10-03)


### Bug Fixes

* **security:** bump org.springframework.boot from 3.5.5 to 3.5.6 ([a24d42b](https://github.com/mpeki/dod/commit/a24d42b7d33fd83c390f62ea2f2a7377fd4a4058))

## [1.20.34](https://github.com/mpeki/dod/compare/v1.20.33...v1.20.34) (2025-09-15)


### Bug Fixes

* **security:** bump org.keycloak:keycloak-core from 26.3.3 to 26.3.4 ([6f85ad6](https://github.com/mpeki/dod/commit/6f85ad62f9b328ae8bda11a2a564be94185c2cf8))

## [1.20.33](https://github.com/mpeki/dod/compare/v1.20.32...v1.20.33) (2025-09-11)


### Bug Fixes

* **security:** bump io.moderne.recipe:rewrite-spring ([2dbc2ce](https://github.com/mpeki/dod/commit/2dbc2ce07c75d3d5cc7a7e2c950316e846c3f7d8))

## [1.20.32](https://github.com/mpeki/dod/compare/v1.20.31...v1.20.32) (2025-09-11)


### Bug Fixes

* **security:** bump org.openrewrite.rewrite from 7.14.0 to 7.16.0 ([f5bda87](https://github.com/mpeki/dod/commit/f5bda873f9808e740328e2e62a6ae0c8cc39cab9))

## [1.20.31](https://github.com/mpeki/dod/compare/v1.20.30...v1.20.31) (2025-09-11)


### Bug Fixes

* **security:** bump org.projectlombok:lombok from 1.18.38 to 1.18.40 ([2929817](https://github.com/mpeki/dod/commit/29298174632a08164257b68dc1f68334a76630eb))

## [1.20.30](https://github.com/mpeki/dod/compare/v1.20.29...v1.20.30) (2025-09-11)


### Bug Fixes

* **security:** bump io.hypersistence:hypersistence-utils-hibernate-63 ([ccc9686](https://github.com/mpeki/dod/commit/ccc9686462a4d418a67ad072b816759546c64f25))
* **security:** bump org.sonarqube from 6.2.0.5505 to 6.3.1.5724 ([8bb85aa](https://github.com/mpeki/dod/commit/8bb85aa11e8c5b662fd2c2fa500790fcddee5136))

## [1.20.29](https://github.com/mpeki/dod/compare/v1.20.28...v1.20.29) (2025-09-09)


### Bug Fixes

* **security:** bump com.gorylenko.gradle-git-properties ([baa898f](https://github.com/mpeki/dod/commit/baa898fc71e24c6a4526081cc5d3a3ffee5827bf))

## [1.20.28](https://github.com/mpeki/dod/compare/v1.20.27...v1.20.28) (2025-09-09)


### Bug Fixes

* **security:** bump org.asciidoctor.jvm.convert from 4.0.4 to 4.0.5 ([59fe5ec](https://github.com/mpeki/dod/commit/59fe5ec746306429d4309776742efb3ed507a650))
* **security:** bump org.springframework.boot from 3.5.4 to 3.5.5 ([9b3f159](https://github.com/mpeki/dod/commit/9b3f159ca4d003c657b20c09aaffec20bed03ca1))

## [1.20.27](https://github.com/mpeki/dod/compare/v1.20.26...v1.20.27) (2025-08-21)


### Bug Fixes

* **security:** bump org.keycloak:keycloak-core from 26.3.2 to 26.3.3 ([9d06e6b](https://github.com/mpeki/dod/commit/9d06e6bbf76fe4b96019ab13ee46ae8409be4442))

## [1.20.26](https://github.com/mpeki/dod/compare/v1.20.25...v1.20.26) (2025-08-19)


### Bug Fixes

* **security:** bump io.moderne.recipe:rewrite-spring ([3eff2c5](https://github.com/mpeki/dod/commit/3eff2c58def88de550596de5cfece664c85fedf5))

## [1.20.25](https://github.com/mpeki/dod/compare/v1.20.24...v1.20.25) (2025-08-18)


### Bug Fixes

* **security:** bump org.seleniumhq.selenium:selenium-java ([6a0e865](https://github.com/mpeki/dod/commit/6a0e8654f9c3836373ba0698248cb7ae73c67da7))

## [1.20.24](https://github.com/mpeki/dod/compare/v1.20.23...v1.20.24) (2025-08-18)


### Bug Fixes

* **security:** bump org.openrewrite.rewrite from 7.12.1 to 7.14.0 ([c7f2dec](https://github.com/mpeki/dod/commit/c7f2dec251b16a5e1c6f20860e7c01648420546a))

## [1.20.23](https://github.com/mpeki/dod/compare/v1.20.22...v1.20.23) (2025-08-08)


### Bug Fixes

* **security:** bump org.junit.jupiter:junit-jupiter-engine ([5c99c49](https://github.com/mpeki/dod/commit/5c99c49f061828183fc5bd7dd730c4cf7a6c931d))

## [1.20.22](https://github.com/mpeki/dod/compare/v1.20.21...v1.20.22) (2025-08-08)


### Bug Fixes

* **security:** bump com.mysql:mysql-connector-j from 9.3.0 to 9.4.0 ([9495e01](https://github.com/mpeki/dod/commit/9495e01d4963581ebf4d9f67a65348d99df39339))

## [1.20.21](https://github.com/mpeki/dod/compare/v1.20.20...v1.20.21) (2025-08-08)


### Bug Fixes

* **security:** bump org.springframework.boot from 3.5.3 to 3.5.4 ([5239090](https://github.com/mpeki/dod/commit/5239090ee89cdb81366bc85c63c883fd70034f6b))

## [1.20.20](https://github.com/mpeki/dod/compare/v1.20.19...v1.20.20) (2025-08-05)


### Bug Fixes

* **security:** bump org.junit.jupiter:junit-jupiter ([632293c](https://github.com/mpeki/dod/commit/632293cfd7defbafcd050d954124d4f615319ec8))

## [1.20.19](https://github.com/mpeki/dod/compare/v1.20.18...v1.20.19) (2025-08-05)


### Bug Fixes

* **security:** bump io.moderne.recipe:rewrite-spring ([9b51540](https://github.com/mpeki/dod/commit/9b515400548256db445902af3662e16f0c406060))

## [1.20.18](https://github.com/mpeki/dod/compare/v1.20.17...v1.20.18) (2025-08-05)


### Bug Fixes

* **security:** bump org.seleniumhq.selenium:selenium-java ([33445a7](https://github.com/mpeki/dod/commit/33445a7bae6949e8e36feeedc12909ad7f8f6af6))

## [1.20.17](https://github.com/mpeki/dod/compare/v1.20.16...v1.20.17) (2025-08-05)


### Bug Fixes

* **security:** bump org.drools:drools-bom from 8.44.2.Final to 10.1.0 ([2466ec7](https://github.com/mpeki/dod/commit/2466ec784c46d4674bea47e4bbf37dbc235276c0))

## [1.20.16](https://github.com/mpeki/dod/compare/v1.20.15...v1.20.16) (2025-07-28)


### Bug Fixes

* prevent NPE in DODCharacter.equals ([#537](https://github.com/mpeki/dod/issues/537)) ([52df2ed](https://github.com/mpeki/dod/commit/52df2edbb5137144ce914057d4dc5c5101c26d1e))

## [1.20.16-rc.1](https://github.com/mpeki/dod/compare/v1.20.15...v1.20.16-rc.1) (2025-07-28)


### Bug Fixes

* prevent NPE in DODCharacter.equals ([#537](https://github.com/mpeki/dod/issues/537)) ([52df2ed](https://github.com/mpeki/dod/commit/52df2edbb5137144ce914057d4dc5c5101c26d1e))

## [1.20.15](https://github.com/mpeki/dod/compare/v1.20.14...v1.20.15) (2025-07-28)


### Bug Fixes

* **security:** update api java version ([#577](https://github.com/mpeki/dod/issues/577)) ([e897dbc](https://github.com/mpeki/dod/commit/e897dbcfc0c53ce1183c03d854dfe21921b80ba5))

## [1.20.14](https://github.com/mpeki/dod/compare/v1.20.13...v1.20.14) (2025-07-28)


### Bug Fixes

* **security:** bump org.projectlombok:lombok from 1.18.30 to 1.18.38 ([#573](https://github.com/mpeki/dod/issues/573)) ([fdce7f3](https://github.com/mpeki/dod/commit/fdce7f3bbf9bb638980ec34c1236a67970ffef9f))

## [1.20.13](https://github.com/mpeki/dod/compare/v1.20.12...v1.20.13) (2025-07-28)


### Bug Fixes

* **security:** bump org.keycloak:keycloak-core from 26.3.0 to 26.3.2 ([#574](https://github.com/mpeki/dod/issues/574)) ([f71b197](https://github.com/mpeki/dod/commit/f71b19741ebaf0d475d3b95824cff5561e6640c9))

## [1.20.12](https://github.com/mpeki/dod/compare/v1.20.11...v1.20.12) (2025-07-28)


### Bug Fixes

* **security:** bump io.hypersistence:hypersistence-utils-hibernate-63 ([#571](https://github.com/mpeki/dod/issues/571)) ([0e6d50e](https://github.com/mpeki/dod/commit/0e6d50e075c9875d240914013ec3e750b1a11a58))

## [1.20.11](https://github.com/mpeki/dod/compare/v1.20.10...v1.20.11) (2025-07-28)


### Bug Fixes

* **security:** bump commons-io:commons-io from 2.19.0 to 2.20.0 ([#570](https://github.com/mpeki/dod/issues/570)) ([870ee9e](https://github.com/mpeki/dod/commit/870ee9e0abc6f2140c722aa3358c606eefdb11f0))

## [1.20.10](https://github.com/mpeki/dod/compare/v1.20.9...v1.20.10) (2025-07-27)


### Bug Fixes

* **security:** bump com.mysql:mysql-connector-j from 8.4.0 to 9.3.0 ([#562](https://github.com/mpeki/dod/issues/562)) ([ae0b9e3](https://github.com/mpeki/dod/commit/ae0b9e340a7c0752943d14f6cbfbfb3046b06f24))
* **security:** bump testcontainers from 1.19.8 to 1.21.3 ([#560](https://github.com/mpeki/dod/issues/560)) ([a2dfb42](https://github.com/mpeki/dod/commit/a2dfb429433382bc8ea785e0ce7cef810d74bcc6))

## [1.20.9](https://github.com/mpeki/dod/compare/v1.20.8...v1.20.9) (2025-07-27)


### Bug Fixes

* **security:** bump org.openrewrite.rewrite from 7.9.0 to 7.12.1 ([#568](https://github.com/mpeki/dod/issues/568)) ([37adcd3](https://github.com/mpeki/dod/commit/37adcd3bdbbf21fef944df065a8200b108a64b78))

## [1.20.8](https://github.com/mpeki/dod/compare/v1.20.7...v1.20.8) (2025-07-26)


### Bug Fixes

* **security:** bump org.seleniumhq.selenium:selenium-grid from 4.22.0 to 4.34.0 ([#557](https://github.com/mpeki/dod/issues/557)) ([0998a71](https://github.com/mpeki/dod/commit/0998a7163497dc1ddc948e1603534bc664ed1f0d))

## [1.20.7](https://github.com/mpeki/dod/compare/v1.20.6...v1.20.7) (2025-07-25)


### Bug Fixes

* **security:** bump com.gorylenko.gradle-git-properties ([#559](https://github.com/mpeki/dod/issues/559)) ([83bbd92](https://github.com/mpeki/dod/commit/83bbd9257c450d9899937d7719df166939dc2f17))

## [1.20.6](https://github.com/mpeki/dod/compare/v1.20.5...v1.20.6) (2025-07-16)


### Bug Fixes

* **DOD-545:** dependencies updated ([7ef6978](https://github.com/mpeki/dod/commit/7ef6978001627e410f6d0260c3855841f632f1c2))
* **frontend:** resolve npm vulnerabilities ([3b016f4](https://github.com/mpeki/dod/commit/3b016f43870e90c25f18b51dfc328d60a04ca433))
* **security:** bump com.google.guava:guava from 32.1.3-jre to 33.3.0-jre ([b9cdc60](https://github.com/mpeki/dod/commit/b9cdc60b4ea350cab43c757c7dfb5d73767dfb3c))
* **security:** bump org.keycloak:keycloak-test-helper ([e7e6e5a](https://github.com/mpeki/dod/commit/e7e6e5a0a59268b56cf2c9bb025cc4b6529e2f06))
* **security:** bump org.springframework.retry:spring-retry ([c9334d8](https://github.com/mpeki/dod/commit/c9334d8daeb71937ffe734e3432c9ec3aa7b3f2b))

## [1.20.5](https://github.com/mpeki/dod/compare/v1.20.4...v1.20.5) (2024-06-25)


### Bug Fixes

* **security:** bump org.seleniumhq.selenium:selenium-grid ([af19d58](https://github.com/mpeki/dod/commit/af19d58ed961463d4d975a620db6e4e755bd4ad1))
* **security:** bump org.seleniumhq.selenium:selenium-java ([937f5b6](https://github.com/mpeki/dod/commit/937f5b6bdf933cc5e9c996c0ad3553332130c313))

## [1.20.4](https://github.com/mpeki/dod/compare/v1.20.3...v1.20.4) (2024-06-25)


### Bug Fixes

* **security:** bump io.awspring.cloud:spring-cloud-aws-starter-secrets-manager ([897e938](https://github.com/mpeki/dod/commit/897e93817997d051b8f37790c3d12e93407e2b35))
* **security:** bump io.spring.dependency-management from 1.1.3 to 1.1.5 ([ad8c1ef](https://github.com/mpeki/dod/commit/ad8c1efd970cd00ba691b8e279128e8a076f2626))
* **security:** update keycloak to version 25.0.0 ([fe20d0d](https://github.com/mpeki/dod/commit/fe20d0d6970ed4806752eb7b6678de5ca277eed0))

## [1.20.3](https://github.com/mpeki/dod/compare/v1.20.2...v1.20.3) (2024-06-23)


### Bug Fixes

* **security:** update logback to version 1.5.6 ([53e3fda](https://github.com/mpeki/dod/commit/53e3fda981e7dde90b6b14faf860dabe685f8a4d))

## [1.20.2](https://github.com/mpeki/dod/compare/v1.20.1...v1.20.2) (2024-06-23)


### Bug Fixes

* **security:** bump org.asciidoctor.jvm.convert from 3.3.2 to 4.0.2 ([13b70bd](https://github.com/mpeki/dod/commit/13b70bd609a51a63f3468424416b0a655d41a0b1))
* **security:** update to jre 21.0.3 ([8a755c9](https://github.com/mpeki/dod/commit/8a755c95d1db27393cedb5f6aff4476d2e874023))

## [1.20.1](https://github.com/mpeki/dod/compare/v1.20.0...v1.20.1) (2024-06-17)


### Bug Fixes

* **security:** bump org.junit.jupiter:junit-jupiter-engine ([b51159a](https://github.com/mpeki/dod/commit/b51159ac922c1239278cc8b8f8b36be08a476152))

# [1.20.0](https://github.com/mpeki/dod/compare/v1.19.2...v1.20.0) (2024-03-14)


### Bug Fixes

* **DOD-344:** This fixes an issue where weapons bought are not shown ([0d7a2c1](https://github.com/mpeki/dod/commit/0d7a2c157c9d9be25c764fb30cf96e65f6d1f587))
* **DOD-384:** fix dodge skill removal ([67ce7e4](https://github.com/mpeki/dod/commit/67ce7e47dd5ef535bf284c36d38f252cb6343664))
* **DOD-419:** Fixes issue where editable elements would not update correctly ([c5bab63](https://github.com/mpeki/dod/commit/c5bab63335b357f0531a0c169def6d9ea2d96b74))
* **DOD-419:** Fixes issue where editable elements would not update correctly ([3c96c4f](https://github.com/mpeki/dod/commit/3c96c4f1b3c61a14edd168732822786a9adb9627))
* **DOD-438:** improve retry logic (I hope) ([27fadee](https://github.com/mpeki/dod/commit/27fadee045b83316e26f2568125526f122a1cc28))
* **DOD-456:** a skill can now be connected to an item ([796bfb8](https://github.com/mpeki/dod/commit/796bfb858003ddc27584bb25945577f22425c551))


### Features

* **DOD-334:** armor can be bought ([ced4d99](https://github.com/mpeki/dod/commit/ced4d99f0d864ff099f38ff3e19e9ee91a13a17f))
* **DOD-341:** rework of buy skills form ([0291f0e](https://github.com/mpeki/dod/commit/0291f0ecbaec492880cc50a512d9f41a2325e89b))
* **DOD-349:** Redesign character cards ([6cafe77](https://github.com/mpeki/dod/commit/6cafe776479ab466f88890a9157558855fd2853d))
* **DOD-386:** adding print character ([b655f7f](https://github.com/mpeki/dod/commit/b655f7fddca66c0b805c1eeac051e6204bae796e))
* **DOD-416:** Making it possible to remove weapons - before activating ([087d094](https://github.com/mpeki/dod/commit/087d0946e8f803c7c7d4db84b1416409dff65f63))
* **DOD-416:** Making it possible to remove weapons - before activating ([97fa547](https://github.com/mpeki/dod/commit/97fa547767a638c34fc049d06da1c43b97bcc7ee))
* **DOD-417:** It is now possible to buy weapons during character creation ([ebaba0a](https://github.com/mpeki/dod/commit/ebaba0a684399d67ae9546f5e8873bc834a2a3e5))
* **DOD-417:** It is now possible to buy weapons during character creation ([1454a03](https://github.com/mpeki/dod/commit/1454a038fcf15314ebe8c3c148d8a19d905b2b21))
* **DOD-418:** Makes it possible to delete a character from the details page ([bbc11e4](https://github.com/mpeki/dod/commit/bbc11e492e8103c4e38a0011d96d63d8d0595e79))
* **DOD-433:** Add server status ([f670db8](https://github.com/mpeki/dod/commit/f670db816ff274ee983b06c379d6c3073f0804ae))
* **DOD-451:** Improves login experience ([0a09b93](https://github.com/mpeki/dod/commit/0a09b93097b71b7ccfc2e84fe894466f5d685197))

## [1.19.2](https://github.com/mpeki/dod/compare/v1.19.1...v1.19.2) (2023-10-26)


### Bug Fixes

* **DOD-408:** Security Patch ([8687675](https://github.com/mpeki/dod/commit/8687675a10c548d4fa92c6a997ac543d6f6e70d7))

## [1.19.1](https://github.com/mpeki/dod/compare/v1.19.0...v1.19.1) (2023-10-25)


### Bug Fixes

* **DOD-405:** Security patch ([805d22a](https://github.com/mpeki/dod/commit/805d22a00990e41d29b54ad014016aff7a4270c1))

# [1.19.0](https://github.com/mpeki/dod/compare/v1.18.1...v1.19.0) (2023-10-23)


### Bug Fixes

* **DOD-348:** Dodge added as free skill ([0f99795](https://github.com/mpeki/dod/commit/0f99795b4020e1eba43e62c76b9b444a5e2942a7))


### Features

* **DOD-378:** add favorite hand to character sheet ([03c8f1a](https://github.com/mpeki/dod/commit/03c8f1a5ce3105c6cf2359b0fea6c471d1fc80cd))
* **DOD-388:** Prepare project for AWS ([ac59225](https://github.com/mpeki/dod/commit/ac592251093316c312b7b032ab82905815d61996))

## [1.18.1](https://github.com/mpeki/dod/compare/v1.18.0...v1.18.1) (2023-10-23)


### Bug Fixes

* **DOD-396:** Security Patch ([c1c3fb0](https://github.com/mpeki/dod/commit/c1c3fb05eeff8bdd467759e6dad7b0d296ff3021))

# [1.18.0](https://github.com/mpeki/dod/compare/v1.17.0...v1.18.0) (2023-09-27)

# [1.18.0-rc.5](https://github.com/mpeki/dod/compare/v1.18.0-rc.4...v1.18.0-rc.5) (2023-10-20)


### Features

* **DOD-388:** Prepare project for AWS ([ac59225](https://github.com/mpeki/dod/commit/ac592251093316c312b7b032ab82905815d61996))

# [1.18.0-rc.4](https://github.com/mpeki/dod/compare/v1.18.0-rc.3...v1.18.0-rc.4) (2023-10-15)


### Features

* **DOD-378:** add favorite hand to character sheet ([03c8f1a](https://github.com/mpeki/dod/commit/03c8f1a5ce3105c6cf2359b0fea6c471d1fc80cd))

# [1.18.0-rc.3](https://github.com/mpeki/dod/compare/v1.18.0-rc.2...v1.18.0-rc.3) (2023-10-15)


### Bug Fixes

* **DOD-371:** Security Patch ([c928db7](https://github.com/mpeki/dod/commit/c928db783909c14e2b74a547090cba064029fc44))


### Features

* **DOD-350:** remove train skill button ([9124a45](https://github.com/mpeki/dod/commit/9124a458919027ada534317e729d712e7a895a4f))
* **DOD-348:** Dodge added as free skill ([0f99795](https://github.com/mpeki/dod/commit/0f99795b4020e1eba43e62c76b9b444a5e2942a7))

# [1.18.0-rc.2](https://github.com/mpeki/dod/compare/v1.18.0-rc.1...v1.18.0-rc.2) (2023-09-27)


### Bug Fixes

* **DOD-371:** Security Patch ([c928db7](https://github.com/mpeki/dod/commit/c928db783909c14e2b74a547090cba064029fc44))

# [1.18.0-rc.1](https://github.com/mpeki/dod/compare/v1.17.0...v1.18.0-rc.1) (2023-09-26)


### Features

* **DOD-350:** remove train skill button ([9124a45](https://github.com/mpeki/dod/commit/9124a458919027ada534317e729d712e7a895a4f))

# [1.17.0](https://github.com/mpeki/dod/compare/v1.16.1...v1.17.0) (2023-09-26)


### Features

* **DOD-277:** Added non-native languages ([31bfaa5](https://github.com/mpeki/dod/commit/31bfaa5a91e1f067f8b9c1e1e0b8bd9aeae80bcd))
* **DOD-278:** Added dwarfs ([0f87f7b](https://github.com/mpeki/dod/commit/0f87f7be02ebe699e7bcfaf537f96f6c0fd616b5))
* **DOD-335:** It is now possible to remove skills before activating ([fe94a9d](https://github.com/mpeki/dod/commit/fe94a9d57c15e8f6851378422c4c561844b5efde))
* **DOD-343:** Blinking buttons now blink less and faster ([ac23236](https://github.com/mpeki/dod/commit/ac23236e04b14a0218b8a06b1e27a0e5993afc66))
* **DOD-353:** I18N introduced ([b3e2a95](https://github.com/mpeki/dod/commit/b3e2a958f70885c394641f41d648020d9a18fbcb))
* **DOD-357:** Translating Character Pages ([fa869a0](https://github.com/mpeki/dod/commit/fa869a0f5c3abd9aceab8ecfa1c3f8bb88fe55e6))

## [1.16.1](https://github.com/mpeki/dod/compare/v1.16.0...v1.16.1) (2023-09-26)


### Bug Fixes

* **DOD-360:** Security patch ([41e30a7](https://github.com/mpeki/dod/commit/41e30a77856145f9ef5a3d371d2a87aa6c7cf111))

# [1.17.0-rc.6](https://github.com/mpeki/dod/compare/v1.17.0-rc.5...v1.17.0-rc.6) (2023-09-26)


### Features

* **DOD-357:** Translating Character Pages ([fa869a0](https://github.com/mpeki/dod/commit/fa869a0f5c3abd9aceab8ecfa1c3f8bb88fe55e6))

# [1.17.0-rc.5](https://github.com/mpeki/dod/compare/v1.17.0-rc.4...v1.17.0-rc.5) (2023-09-25)


### Features

* **DOD-278:** Added dwarfs ([0f87f7b](https://github.com/mpeki/dod/commit/0f87f7be02ebe699e7bcfaf537f96f6c0fd616b5))

# [1.17.0-rc.4](https://github.com/mpeki/dod/compare/v1.17.0-rc.3...v1.17.0-rc.4) (2023-09-23)


### Features

* **DOD-353:** I18N introduced ([b3e2a95](https://github.com/mpeki/dod/commit/b3e2a958f70885c394641f41d648020d9a18fbcb))

# [1.17.0-rc.3](https://github.com/mpeki/dod/compare/v1.17.0-rc.2...v1.17.0-rc.3) (2023-09-22)


### Features

* **DOD-277:** Added non-native languages ([31bfaa5](https://github.com/mpeki/dod/commit/31bfaa5a91e1f067f8b9c1e1e0b8bd9aeae80bcd))

# [1.17.0-rc.2](https://github.com/mpeki/dod/compare/v1.17.0-rc.1...v1.17.0-rc.2) (2023-09-22)


### Features

* **DOD-343:** Blinking buttons now blink less and faster ([ac23236](https://github.com/mpeki/dod/commit/ac23236e04b14a0218b8a06b1e27a0e5993afc66))

# [1.17.0-rc.1](https://github.com/mpeki/dod/compare/v1.16.0...v1.17.0-rc.1) (2023-09-22)


### Features

* **DOD-335:** It is now possible to remove skills before activating ([fe94a9d](https://github.com/mpeki/dod/commit/fe94a9d57c15e8f6851378422c4c561844b5efde))

# [1.16.0](https://github.com/mpeki/dod/compare/v1.15.0...v1.16.0) (2023-09-21)


### Bug Fixes

* **DOD-319:** Fix keyboard shortcut handling in Character pages ([295722c](https://github.com/mpeki/dod/commit/295722c70eed03baa2d8a2a07d1ab2d4b4eab742))


### Features

* **DOD-264:** Now we build the UI ([a0935b2](https://github.com/mpeki/dod/commit/a0935b24c2a30a31d56c8b2419c0677d6642584b))
* **DOD-268:** Quiet down sql output in prod ([28d4b58](https://github.com/mpeki/dod/commit/28d4b58a1e418ccb412abdded0d31ecd8cf6016e))
* **DOD-296:** initializing game now retries on connection error ([9a8ffb0](https://github.com/mpeki/dod/commit/9a8ffb01195658d2fb4929a85591789ec61fad62))
* **DOD-298:** Added Keycloak as auth provider ([db7d128](https://github.com/mpeki/dod/commit/db7d12805b2f62856d86913ce6393538b11898ef))
* **DOD-300:** Introducing Selenium tests ([1414a9c](https://github.com/mpeki/dod/commit/1414a9ce7c1158d5dede11d47e896fbeb6e4ed38))
* **DOD-302:** Characters now have an owner ([b09f17e](https://github.com/mpeki/dod/commit/b09f17e1d72623db427fcb2954c169b686fb7b08))
* **DOD-309:** Added Settings Page v0 ([ef69163](https://github.com/mpeki/dod/commit/ef69163bf10dc62d809ccbe8e3ad9c754213d213))
* **DOD-311:** Character activation can now be done in the Character Details page ([98a309f](https://github.com/mpeki/dod/commit/98a309fbc8a2b6263a15c0f81fc619bfbbc24a98))
* **DOD-312:** Enforce max player limit ([9703fdd](https://github.com/mpeki/dod/commit/9703fdd307fd94691de33992fee7b2daf5bc5340))
* **DOD-314:** added tab navigation via keyboard ([d658f91](https://github.com/mpeki/dod/commit/d658f915728ef71a3c15dcbe7dc2e4480a91b1d5))
* **DOD-316:** added The Wilderness ([3d18a03](https://github.com/mpeki/dod/commit/3d18a03546ca7ea9b94ec8e7a801657e83374170))
* **DOD-318:** adds keyboard shortcuts to character pages ([d1dcf1e](https://github.com/mpeki/dod/commit/d1dcf1eeb8d7007a67e44387d33623fd9b22a912))

# [1.16.0-rc.13](https://github.com/mpeki/dod/compare/v1.16.0-rc.12...v1.16.0-rc.13) (2023-09-21)


### Features

* **DOD-268:** Quiet down sql output in prod ([28d4b58](https://github.com/mpeki/dod/commit/28d4b58a1e418ccb412abdded0d31ecd8cf6016e))

# [1.16.0-rc.12](https://github.com/mpeki/dod/compare/v1.16.0-rc.11...v1.16.0-rc.12) (2023-09-21)


### Bug Fixes

* **DOD-319:** Fix keyboard shortcut handling in Character pages ([295722c](https://github.com/mpeki/dod/commit/295722c70eed03baa2d8a2a07d1ab2d4b4eab742))

# [1.16.0-rc.11](https://github.com/mpeki/dod/compare/v1.16.0-rc.10...v1.16.0-rc.11) (2023-09-20)


### Features

* **DOD-312:** Enforce max player limit ([9703fdd](https://github.com/mpeki/dod/commit/9703fdd307fd94691de33992fee7b2daf5bc5340))

# [1.16.0-rc.10](https://github.com/mpeki/dod/compare/v1.16.0-rc.9...v1.16.0-rc.10) (2023-09-18)


### Features

* **DOD-318:** adds keyboard shortcuts to character pages ([d1dcf1e](https://github.com/mpeki/dod/commit/d1dcf1eeb8d7007a67e44387d33623fd9b22a912))

# [1.16.0-rc.9](https://github.com/mpeki/dod/compare/v1.16.0-rc.8...v1.16.0-rc.9) (2023-09-17)


### Features

* **DOD-316:** added The Wilderness ([3d18a03](https://github.com/mpeki/dod/commit/3d18a03546ca7ea9b94ec8e7a801657e83374170))

# [1.16.0-rc.8](https://github.com/mpeki/dod/compare/v1.16.0-rc.7...v1.16.0-rc.8) (2023-09-17)


### Features

* **DOD-314:** added tab navigation via keyboard ([d658f91](https://github.com/mpeki/dod/commit/d658f915728ef71a3c15dcbe7dc2e4480a91b1d5))

# [1.16.0-rc.7](https://github.com/mpeki/dod/compare/v1.16.0-rc.6...v1.16.0-rc.7) (2023-09-16)


### Features

* **DOD-311:** Character activation can now be done in the Character Details page ([98a309f](https://github.com/mpeki/dod/commit/98a309fbc8a2b6263a15c0f81fc619bfbbc24a98))

# [1.16.0-rc.6](https://github.com/mpeki/dod/compare/v1.16.0-rc.5...v1.16.0-rc.6) (2023-09-16)


### Features

* **DOD-309:** Added Settings Page v0 ([ef69163](https://github.com/mpeki/dod/commit/ef69163bf10dc62d809ccbe8e3ad9c754213d213))

# [1.16.0-rc.5](https://github.com/mpeki/dod/compare/v1.16.0-rc.4...v1.16.0-rc.5) (2023-09-14)


### Features

* **DOD-302:** Characters now have an owner ([b09f17e](https://github.com/mpeki/dod/commit/b09f17e1d72623db427fcb2954c169b686fb7b08))

# [1.16.0-rc.4](https://github.com/mpeki/dod/compare/v1.16.0-rc.3...v1.16.0-rc.4) (2023-09-13)


### Features

* **DOD-300:** Introducing Selenium tests ([1414a9c](https://github.com/mpeki/dod/commit/1414a9ce7c1158d5dede11d47e896fbeb6e4ed38))

# [1.16.0-rc.3](https://github.com/mpeki/dod/compare/v1.16.0-rc.2...v1.16.0-rc.3) (2023-09-09)


### Features

* **DOD-298:** Added Keycloak as auth provider ([db7d128](https://github.com/mpeki/dod/commit/db7d12805b2f62856d86913ce6393538b11898ef))

# [1.16.0-rc.2](https://github.com/mpeki/dod/compare/v1.16.0-rc.1...v1.16.0-rc.2) (2023-07-21)


### Features

* **DOD-296:** initializing game now retries on connection error ([9a8ffb0](https://github.com/mpeki/dod/commit/9a8ffb01195658d2fb4929a85591789ec61fad62))

# [1.16.0-rc.1](https://github.com/mpeki/dod/compare/v1.15.0...v1.16.0-rc.1) (2023-07-18)


### Features

* **DOD-264:** Now we build the UI ([a0935b2](https://github.com/mpeki/dod/commit/a0935b24c2a30a31d56c8b2419c0677d6642584b))

# [1.15.0](https://github.com/mpeki/dod/compare/v1.14.0...v1.15.0) (2023-07-14)


### Bug Fixes

* **DOD-286:** Right leg now has same HP as left ([b6f0d73](https://github.com/mpeki/dod/commit/b6f0d7338830b32eb6297e1e68c4019b03ddd983))


### Features

* **DOD-102:** added character weight and weight carried ([7cd7055](https://github.com/mpeki/dod/commit/7cd7055f0225fe08899a607f7a4b5d2af20c2566))
* **DOD-103:** API now returns movement points ([bc4e953](https://github.com/mpeki/dod/commit/bc4e953018d5942209b4d18ab46b028195436548))
* **DOD-280:** Added movement point to the UI ([6aff87b](https://github.com/mpeki/dod/commit/6aff87b582ea79eb56e80cb56bb01a2a3f73e249))
* **DOD-288:** UI Improvements ([a354acd](https://github.com/mpeki/dod/commit/a354acd0bb22f172e197bd53694c28560f98f7b1))

# [1.15.0-rc.5](https://github.com/mpeki/dod/compare/v1.15.0-rc.4...v1.15.0-rc.5) (2023-07-14)


### Features

* **DOD-280:** Added movement point to the UI ([6aff87b](https://github.com/mpeki/dod/commit/6aff87b582ea79eb56e80cb56bb01a2a3f73e249))

# [1.15.0-rc.4](https://github.com/mpeki/dod/compare/v1.15.0-rc.3...v1.15.0-rc.4) (2023-07-14)


### Features

* **DOD-103:** API now returns movement points ([bc4e953](https://github.com/mpeki/dod/commit/bc4e953018d5942209b4d18ab46b028195436548))

# [1.15.0-rc.3](https://github.com/mpeki/dod/compare/v1.15.0-rc.2...v1.15.0-rc.3) (2023-07-14)


### Bug Fixes

* **DOD-286:** Right leg now has same HP as left ([b6f0d73](https://github.com/mpeki/dod/commit/b6f0d7338830b32eb6297e1e68c4019b03ddd983))

# [1.15.0-rc.2](https://github.com/mpeki/dod/compare/v1.15.0-rc.1...v1.15.0-rc.2) (2023-07-14)


### Features

* **DOD-288:** UI Improvements ([a354acd](https://github.com/mpeki/dod/commit/a354acd0bb22f172e197bd53694c28560f98f7b1))

# [1.15.0-rc.1](https://github.com/mpeki/dod/compare/v1.14.0...v1.15.0-rc.1) (2023-07-13)


### Features

* **DOD-102:** added character weight and weight carried ([7cd7055](https://github.com/mpeki/dod/commit/7cd7055f0225fe08899a607f7a4b5d2af20c2566))

# [1.14.0](https://github.com/mpeki/dod/compare/v1.13.0...v1.14.0) (2023-07-12)


### Bug Fixes

* **DOD-249:** added CONTRIBUTING.md first version ([e88c1cb](https://github.com/mpeki/dod/commit/e88c1cbfb797e6a6b5dfb0e3031a701837a33144))
* **DOD-259:** Activate character now refreshes card ([cee374c](https://github.com/mpeki/dod/commit/cee374c6a9e96fc4b5c4a2a2ccbc20bb01ee64a9))


### Features

* **DOD-247:** highlighting name when hovering ([58e92e5](https://github.com/mpeki/dod/commit/58e92e55d2a5ad99e3a3fef3efed325db3e6f0d8))
* **DOD-252:** remove bought skills from available skills ([#282](https://github.com/mpeki/dod/issues/282)) ([16d20e0](https://github.com/mpeki/dod/commit/16d20e084190b75bd19941ec6d34c0c24c88a6ff))
* **DOD-257:** When listing skills, B skills are now marked ([182e8fc](https://github.com/mpeki/dod/commit/182e8fc899439f459d564b152365999f4d7553e4))
* **DOD-261:** Allow linking skills to items ([27f33de](https://github.com/mpeki/dod/commit/27f33dec4725d0f8370a95b26cf39c87a446e402))

# [1.14.0-rc.5](https://github.com/mpeki/dod/compare/v1.14.0-rc.4...v1.14.0-rc.5) (2023-07-10)


### Features

* **DOD-252:** remove bought skills from available skills ([#282](https://github.com/mpeki/dod/issues/282)) ([16d20e0](https://github.com/mpeki/dod/commit/16d20e084190b75bd19941ec6d34c0c24c88a6ff))

# [1.14.0-rc.4](https://github.com/mpeki/dod/compare/v1.14.0-rc.3...v1.14.0-rc.4) (2023-07-10)


### Features

* **DOD-261:** Allow linking skills to items ([27f33de](https://github.com/mpeki/dod/commit/27f33dec4725d0f8370a95b26cf39c87a446e402))

# [1.14.0-rc.3](https://github.com/mpeki/dod/compare/v1.14.0-rc.2...v1.14.0-rc.3) (2023-07-05)


### Bug Fixes

* **DOD-259:** Activate character now refreshes card ([cee374c](https://github.com/mpeki/dod/commit/cee374c6a9e96fc4b5c4a2a2ccbc20bb01ee64a9))

# [1.14.0-rc.2](https://github.com/mpeki/dod/compare/v1.14.0-rc.1...v1.14.0-rc.2) (2023-07-05)


### Features

* **DOD-257:** When listing skills, B skills are now marked ([182e8fc](https://github.com/mpeki/dod/commit/182e8fc899439f459d564b152365999f4d7553e4))

# [1.14.0-rc.1](https://github.com/mpeki/dod/compare/v1.13.1-rc.1...v1.14.0-rc.1) (2023-07-05)


### Features

* **DOD-247:** highlighting name when hovering ([58e92e5](https://github.com/mpeki/dod/commit/58e92e55d2a5ad99e3a3fef3efed325db3e6f0d8))

## [1.13.1-rc.1](https://github.com/mpeki/dod/compare/v1.13.0...v1.13.1-rc.1) (2023-07-05)


### Bug Fixes

* **DOD-249:** added CONTRIBUTING.md first version ([e88c1cb](https://github.com/mpeki/dod/commit/e88c1cbfb797e6a6b5dfb0e3031a701837a33144))

# [1.13.0](https://github.com/mpeki/dod/compare/v1.12.0...v1.13.0) (2023-07-05)


### Bug Fixes

* **DOD-249:** Improve code stability ([eaa6c27](https://github.com/mpeki/dod/commit/eaa6c27adbfd3e93657750e60d25df02cab8821a))
* **DOD-249:** updated banner.txt ([fb38de4](https://github.com/mpeki/dod/commit/fb38de4943c639358462368e07610775f73b8001))
* **DOD-253:** Release pipeline should fetch main changes ([92bc5de](https://github.com/mpeki/dod/commit/92bc5de54b4d65a67964dfdae96a1fb7084704a2))


### Features

* **DOD-124:** Skill training is now possible ([8037686](https://github.com/mpeki/dod/commit/8037686658c86861bc8cde2007efbe54599f0dff))
* **DOD-85:** Buy FV for exp ([cceec13](https://github.com/mpeki/dod/commit/cceec13a45254d2ccbfae889f126b8c5f39a89fc))

# [1.12.0](https://github.com/mpeki/dod/compare/v1.11.0...v1.12.0) (2023-07-03)


### Features

* **DOD-246:** edit name ([b1ff0f6](https://github.com/mpeki/dod/commit/b1ff0f653cd9c6a778d50beb8e7c563433b41e80))

# [1.11.0](https://github.com/mpeki/dod/compare/v1.10.0...v1.11.0) (2023-06-30)


### Features

* **DOD-101:** Coin and items ([6c6161b](https://github.com/mpeki/dod/commit/6c6161b96e1f3a52c67f5807f4cc5de623d8fcb7))

# [1.10.0](https://github.com/mpeki/dod/compare/v1.9.0...v1.10.0) (2023-05-20)


### Features

* **DOD-243:** Added items and hit points ([847e4bb](https://github.com/mpeki/dod/commit/847e4bbc22da2500c49740724eae182feef26336))

# [1.9.0](https://github.com/mpeki/dod/compare/v1.8.3...v1.9.0) (2023-05-07)


### Features

* **DOD-241:** UI Overhaul ([da59f49](https://github.com/mpeki/dod/commit/da59f49954abc89a5333cbbfae039350d5cfa2da))

## [1.8.3](https://github.com/mpeki/dod/compare/v1.8.2...v1.8.3) (2023-05-03)


### Bug Fixes

* **DOD-231:** Category B skills can now be trained ([a365122](https://github.com/mpeki/dod/commit/a3651220a44fb8725a819a62e5d83340e8bc1973))

## [1.8.2](https://github.com/mpeki/dod/compare/v1.8.1...v1.8.2) (2023-05-03)


### Bug Fixes

* **DOD-239:** This fixes CVE-2022-25881 ([8b9daa3](https://github.com/mpeki/dod/commit/8b9daa3a0e758e03af292fde92454cb83704d803))

## [1.8.1](https://github.com/mpeki/dod/compare/v1.8.0...v1.8.1) (2023-05-01)


### Bug Fixes

* **DOD-236:** Character activation possible when BSPs below 10 ([5078910](https://github.com/mpeki/dod/commit/5078910babbf003a1851ce78b268f0af186f0ac6))

# [1.8.0](https://github.com/mpeki/dod/compare/v1.7.0...v1.8.0) (2023-04-25)


### Features

* **DOD-225:** Backend changes for completing player ([dfb1e9f](https://github.com/mpeki/dod/commit/dfb1e9f70c0db96a16ccf7d885d67a2b017e93a8))
* **DOD-226:** Frontend changes for completing a character ([f8c8b43](https://github.com/mpeki/dod/commit/f8c8b438b422d6885ef3a29e73b3ff82386392ba))

# [1.7.0](https://github.com/mpeki/dod/compare/v1.6.0...v1.7.0) (2023-04-25)


### Features

* **DOD-223:** Buy skill form - display current BSPs and BSP cost ([71c387a](https://github.com/mpeki/dod/commit/71c387a36140b9a1eb646b2c50cc5c2aed9236d0))

# [1.6.0](https://github.com/mpeki/dod/compare/v1.5.0...v1.6.0) (2023-04-23)


### Features

* **DOD-211:** Character creation and details improved ([3dc1d11](https://github.com/mpeki/dod/commit/3dc1d111adbcb8c319e80514120aae0ebd881a62))

# [1.5.0](https://github.com/mpeki/dod/compare/v1.4.0...v1.5.0) (2023-04-09)


### Features

* **199:** Use @Tsid on all entities ([44ad2e2](https://github.com/mpeki/dod/commit/44ad2e283d12490ab96911c87cfee09a18321651))

# [1.4.0](https://github.com/mpeki/dod/compare/v1.3.0...v1.4.0) (2023-04-09)


### Features

* **DOD-140:** Buy skills UI ([4fabcbd](https://github.com/mpeki/dod/commit/4fabcbd9abf8311176f3635a1e767d422fb7a12b))

# [1.3.0](https://github.com/mpeki/dod/compare/v1.2.1...v1.3.0) (2022-11-23)


### Features

* **DOD-139:** List skills ([4cfbfc7](https://github.com/mpeki/dod/commit/4cfbfc7cf09cf81e3f197d434c33dcd76328ded9))
* **DOD-159:** allow project to run in GitHub Codespace ([136bc2e](https://github.com/mpeki/dod/commit/136bc2e3ce9833457cc51f1293b876c705e098b9))

## [1.2.1](https://github.com/mpeki/dod/compare/v1.2.0...v1.2.1) (2022-11-21)


### Bug Fixes

* **DOD-156:** cannot fetch all characters after skill is bought ([bb6ac83](https://github.com/mpeki/dod/commit/bb6ac83c7b2ef7a9044135940b2b25aff450f5bb))

# [1.2.0](https://github.com/mpeki/dod/compare/v1.1.0...v1.2.0) (2022-11-21)


### Features

* **DOD-154:** Added info endpoint to actuator ([ee7f45f](https://github.com/mpeki/dod/commit/ee7f45fc86e3b4ad44e09c9922373cd7d6399d2a))

# [1.1.0](https://github.com/mpeki/dod/compare/v1.0.2...v1.1.0) (2022-11-14)


### Bug Fixes

* publish release from corret branch ([83d8e8b](https://github.com/mpeki/dod/commit/83d8e8bdf0d603091866a408d0929775796b734a))
* renamed BATTLE skill group to COMBAT ([eb1f0b4](https://github.com/mpeki/dod/commit/eb1f0b49f808d2a00e3b50f44aec56cbc4cbab5d))
* updated semrel versions and some dependencies ([93922e9](https://github.com/mpeki/dod/commit/93922e9b51d8a13291d2aca797f62a700ac441ab))


### Features

* **DOD-123:** create/view character (UI) ([9247597](https://github.com/mpeki/dod/commit/92475975fb887f2e653991f085a5eaab92db5222))
* **DOD-123:** create/view character (UI) ([dd9c267](https://github.com/mpeki/dod/commit/dd9c267f8a4295b965d5658223136c0b6fd7b13c))

## [1.0.2](https://github.com/mpeki/dod/compare/v1.0.1...v1.0.2) (2022-11-13)


### Bug Fixes

* publish release from corret branch ([ffc52a3](https://github.com/mpeki/dod/commit/ffc52a33d3a5cd4c7716722d6327a142dba1db35))

## [1.0.1](https://github.com/mpeki/dod/compare/v1.0.0...v1.0.1) (2022-11-13)


### Bug Fixes

* updated semrel versions and some dependencies ([c7762ba](https://github.com/mpeki/dod/commit/c7762ba072095836d41a9290548f50047163499f))

# 1.0.0 (2022-10-18)


### Bug Fixes

* **DOD-98:** basetrait group now follows current value ([bd96da8](https://github.com/mpeki/dod/commit/bd96da81ed23392635c9a79b4dc014a4b98f2974))
* frontend/Dockerfile to reduce vulnerabilities ([b5753cb](https://github.com/mpeki/dod/commit/b5753cbc749034746c5c90908131640557c8d891))


### Features

* changing base image to alpine ([973f684](https://github.com/mpeki/dod/commit/973f6842185ea910653c2fec86711c219d3b5b84))
* **DOD-15:** Datamodel expanded ([968e763](https://github.com/mpeki/dod/commit/968e763bc51722c8b32c438841772df49c0f7dd8))
* **DOD-17:** Added Drools Support ([4542033](https://github.com/mpeki/dod/commit/454203310c3a3e8e4999165d33212518cba3b8b8))
* **DOD-19:** Age based modifiers implemented ([edda466](https://github.com/mpeki/dod/commit/edda46619406e9966e3c875fccbd181fdb709813))
* **DOD-24:** Adding a frontend ([a4ddbae](https://github.com/mpeki/dod/commit/a4ddbae0ccd93aec5d32f7ab2ab6c7c3f4861bad))
* **DOD-29:** Implemented hero flag ([12e4469](https://github.com/mpeki/dod/commit/12e4469ef0a3607b322c5f7f26ffe60bcd7655d3))
* **DOD-30:** Implement first version of change requests ([1844c30](https://github.com/mpeki/dod/commit/1844c307b66ebe96fd48d245faf975c31a00261f))
* **DOD-33:** give char a body ([048a158](https://github.com/mpeki/dod/commit/048a158ebae5caac79fcdae6fa190d969cbb2a42))
* **DOD-37:** add damage bonus to character ([f11e1cd](https://github.com/mpeki/dod/commit/f11e1cd709c436921841486294a8ee2f71767e7e))
* **DOD-4:** support sematic-release ([61152eb](https://github.com/mpeki/dod/commit/61152ebc8e8aa6a8cdb2f823630814914ce63be7))
* **DOD-53:** adding skills to the datamodel ([6c6044a](https://github.com/mpeki/dod/commit/6c6044ae2886c8473e35ea1cadc72c3f6d4d65ef))
* **DOD-54:** Add a favorite hand ([470c873](https://github.com/mpeki/dod/commit/470c8737d0d351a1ecee5e55f0e16376358c0007))
* **DOD-55:** Implemented social status ([d072b9a](https://github.com/mpeki/dod/commit/d072b9a9361bfe8d880eb35e2cfdb11a56b4030a))
* **DOD-56:** Implemented looks ([48309d0](https://github.com/mpeki/dod/commit/48309d0005611b2243f9c2bd00aa6a1ffff3fd56))
* **DOD-60:** setup initial restdoc ([597d879](https://github.com/mpeki/dod/commit/597d87948610694cd658201eff5d970193081af0))
* **DOD-61:** added thieving skills ([0481053](https://github.com/mpeki/dod/commit/0481053914e2eb1e58eb237c936ec511882d6da1))
* **DOD-62:** Skill resource created ([1fccf66](https://github.com/mpeki/dod/commit/1fccf6681e96490a571c68faae5b8a8c50ab4104))
* **DOD-68:** added config for combat skills ([caa26da](https://github.com/mpeki/dod/commit/caa26dab890097f7515da329c63bca24140462f2))
* **DOD-6:** Allow builds via Gradle ([39d7d2e](https://github.com/mpeki/dod/commit/39d7d2edc07015530d05ed71fbed8e2c4e4f2af6))
* **DOD-71:** Characters can now buy skills ([f281ed4](https://github.com/mpeki/dod/commit/f281ed4d99760dec2ae41ef95cb767348070040f))
* **DOD-83:** implement different cost for A and B category skills ([06f185f](https://github.com/mpeki/dod/commit/06f185f710a6aa2add53931afe7d6839f06df5a8))
* **DOD-89:** added wilderness skills ([7d48593](https://github.com/mpeki/dod/commit/7d48593207127bd7c7f291b6f4f7506d2e9051df))
* **DOD-91:** added communication skills ([79dfc9e](https://github.com/mpeki/dod/commit/79dfc9ef241ef72aaca327eef76f410463ad28b1))
* **DOD-92:** Added perception and knowledge skills ([2fc0013](https://github.com/mpeki/dod/commit/2fc00136b5916667bbdb3f228b8abb4480a90d63))

# [1.0.0-alpha.23](https://github.com/mpeki/dod/compare/v1.0.0-alpha.22...v1.0.0-alpha.23) (2022-10-16)


### Features

* **DOD-89:** added wilderness skills ([7d48593](https://github.com/mpeki/dod/commit/7d48593207127bd7c7f291b6f4f7506d2e9051df))
