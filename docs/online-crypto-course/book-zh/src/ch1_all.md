## 关于本译本

本文件是 Dan Boneh 与 Victor Shoup 所著免费教材 **A Graduate Course in Applied Cryptography**（Version 0.6，2023 年 1 月）第 1 章“引言”的简体中文精译版，对应原书第 1–2 页。

阅读说明：

- 原书第 1 章“引言（Introduction）”是一章未写出的占位章节：原书目录列有该章及其中两节的标题，并把该章正文的页码留作第 1–2 页，但原书 PDF 正文在目录末页（第 xviii 页）之后直接进入 Part I“Secret key cryptography”（第 3 页），第 1–2 页的正文并不存在。本地 PDF 与官方 Version 0.6 PDF 的 MD5 校验值一致，并非文件缺失所致。本译本照实呈现这一情况，不虚构正文；读者可直接从第 2 章“加密”开始阅读。
- 数学记号沿用原书：← 表示采样或赋值，←R 表示均匀随机采样，∈ 表示属于，⊕ 表示按位异或，^ 表示上标（如 2^n），□ 表示证明或示例结束，|x| 表示长度或集合大小。
- 专业术语首次出现时给出英文原文，便于与课程视频、论文对照。术语表见文末附录。
- 本译本供学习参考，版权归原作者所有；如译文与原文有出入，以英文原版为准。

[[PAGEBREAK]]

# 第 1 章　引言

<!-- 原书第 1 页 -->

原书第 1 章“引言（Introduction）”在 Version 0.6（2023 年 1 月）中是一章未写出的占位章节。原书目录在第 1 页列出该章及其中两节，但原书正文并没有渲染出第 1–2 页的任何文字：目录的最后一页（罗马数字第 xviii 页）之后，直接就是 Part I“Secret key cryptography（私钥密码学）”的扉页（第 3 页），随后第 2 章“加密（Encryption）”从第 4 页开始。

本章没有正文、图、表或习题可译。以下仅照录原书目录所载的两节标题并将其译出（两节均标注为从第 1 页开始），作为原书该章的占位说明。

## 1.1　古典密码（Historic ciphers）

<!-- 原书第 1 页 -->

本节标题为“Historic ciphers”，即古典密码（historic ciphers）。原书目录标注本节从第 1 页开始；原书 Version 0.6 未写出本节正文，故无译文。

## 1.2　全书通用术语（Terminology used throughout the book）

<!-- 原书第 1 页 -->

本节标题为“Terminology used throughout the book”，即全书通用术语（terminology used throughout the book）。原书目录标注本节从第 1 页开始；原书 Version 0.6 未写出本节正文，故无译文。全书实际使用的通用记号与术语散见于后续各章并随文定义，本译本已将各章关键术语汇编为文末附录的术语表。

[[PAGEBREAK]]
## 附录：术语表

| 英文 | 中文 |
|---|---|
| 0-RTT (zero round trip data) | 0-RTT（零往返数据） |
| accumulator | 累加器 |
| accepting conversation | 可接受对话 |
| active attack | 主动攻击 |
| adaptive security | 自适应安全 |
| advantage | 优势 |
| adversary / attacker | 攻击者 |
| AEAD (authenticated encryption with associated data) | 带关联数据的认证加密（AEAD） |
| AES (Advanced Encryption Standard) | 高级加密标准（AES） |
| aggregate signature | 聚合签名 |
| algorithmic attack | 算法攻击 |
| anonymous IBE | 匿名 IBE |
| anonymous key exchange | 匿名密钥交换 |
| associated data | 关联数据 |
| attack game | 攻击游戏 |
| attribute-based encryption (ABE) | 属性基加密（ABE） |
| auction | 拍卖 |
| authenticated data structure | 认证数据结构 |
| authenticated encryption | 认证加密 |
| authenticated key exchange (AKE) | 认证密钥交换（AKE） |
| baby step/giant step (BSGS) | 小步大步法（BSGS） |
| bilinear Diffie–Hellman (BDH) | 双线性 Diffie–Hellman（BDH） |
| bilinear map | 双线性映射 |
| binding | 绑定性 |
| birthday attack | 生日攻击 |
| bit commitment | 比特承诺 |
| bit string | 比特串 |
| bit-wise | 比特级 |
| Bleichenbacher attack | Bleichenbacher 攻击（针对 RSA-PKCS1 的填充预言机攻击） |
| block cipher | 分组密码 |
| block-wise | 块级 |
| BLS signature | BLS 签名 |
| BLS signature aggregation | BLS 签名聚合 |
| broadcast authentication | 广播认证 |
| Bulletproofs | Bulletproofs（压缩 Sigma 协议） |
| capacity | 容量 |
| Carter-Wegman MAC | Carter-Wegman MAC |
| CBC mode | CBC 模式（密码分组链接模式） |
| CBC-MAC | CBC-MAC |
| CDH assumption | CDH 假设（计算 Diffie-Hellman 假设） |
| certificate | 证书 |
| certificate authority (CA) | 证书颁发机构（CA） |
| certificate request | 证书请求 |
| channel binding | 信道绑定 |
| Chaum–Pedersen protocol | Chaum–Pedersen 协议 |
| challenge | 挑战 |
| challenge space | 挑战空间 |
| challenge-response protocol | 挑战-响应协议 |
| chosen ciphertext attack (CCA) | 选择密文攻击 |
| chosen ciphertext security (CCA security) | 选择密文安全性 |
| chosen message attack | 选择消息攻击 |
| chosen plaintext attack (CPA) | 选择明文攻击 |
| cipher | 密码算法；密码 |
| cipher block chaining | 密码分组链接 |
| ciphertext | 密文 |
| ciphertext integrity | 密文完整性 |
| ciphertext space | 密文空间 |
| ciphertext stealing | 密文窃取 |
| claim | 断言 |
| client | 客户端 |
| CMAC | CMAC |
| co-CDH assumption | co-CDH 假设 |
| coin flipping | 抛硬币 |
| collision | 碰撞 |
| collision resistance | 抗碰撞性 |
| collision-resistant hash function | 抗碰撞哈希函数 |
| commitment | 承诺 |
| commitment scheme | 承诺方案 |
| compatible (instances) | 兼容的（实例） |
| composite order group | 合数阶群 |
| compression function | 压缩函数 |
| computational cipher | 计算密码 |
| computational indistinguishability | 计算不可区分性 |
| computational UHF | 计算型 UHF |
| computational zero knowledge (cZK) | 计算零知识（cZK） |
| continued fraction | 连分数 |
| conversation | 对话 |
| corollary | 推论 |
| correctness | 正确性 |
| corrupt user | 腐败用户 |
| counter | 计数器 |
| counter mode (CTR) | 计数器模式 |
| credential | 凭证 |
| cryptanalysis | 密码分析 |
| d-CDH assumption | d-CDH 假设 |
| data block | 数据块 |
| Davies-Meyer construction | Davies-Meyer 构造 |
| DDH assumption | DDH 假设（判定 Diffie-Hellman 假设） |
| decryption oracle | 解密预言机 |
| delayed authentication | 延迟认证 |
| DEM (data encapsulation mechanism) | 数据封装机制（DEM） |
| deniability | 可否认性 |
| DES (Data Encryption Standard) | 数据加密标准（DES） |
| deterministic counter mode | 确定性计数器模式 |
| dictionary attack | 字典攻击 |
| digest | 摘要 |
| digital signature | 数字签名 |
| direct attack | 直接攻击 |
| discrete logarithm | 离散对数 |
| distinguisher | 区分器 |
| domain extension | 定义域扩展 |
| eavesdropping | 窃听 |
| eavesdropping identity protection | 窃听身份保护 |
| ECBC | ECBC |
| ECDH (elliptic curve Diffie–Hellman) | 椭圆曲线 Diffie–Hellman（ECDH） |
| ECDSA (elliptic curve digital signature algorithm) | 椭圆曲线数字签名算法（ECDSA） |
| Edwards curve | Edwards 曲线 |
| effective session key | 有效会话密钥 |
| ElGamal encryption | ElGamal 加密 |
| elliptic curve | 椭圆曲线 |
| elliptic curve discrete logarithm problem (ECDLP) | 椭圆曲线离散对数问题（ECDLP） |
| elliptic curve method (ECM) | 椭圆曲线方法（ECM） |
| embedding degree | 嵌入度 |
| enclave | 安全区（enclave） |
| encrypt-then-MAC | 先加密后 MAC（EtM） |
| encrypt-then-prove | 先加密后证明 |
| encrypted PRF | 加密 PRF |
| encryption oracle | 加密预言机 |
| encryption scheme | 加密方案 |
| entropy | 熵 |
| entropy source | 熵源 |
| ETDF (encryption using a trapdoor function) | 用陷门函数加密（ETDF） |
| EUF-CMA (existential unforgeability under chosen message attack) | 选择消息攻击下的存在性不可伪造（EUF-CMA） |
| Even-Mansour block cipher | Even-Mansour 分组密码 |
| example | 例 |
| exercise | 习题 |
| exhaustive search | 穷举搜索 |
| existential forgery | 存在性伪造 |
| existential unforgeability | 存在性不可伪造 |
| expansion factor | 扩展因子 |
| explicit key confirmation | 显式密钥确认 |
| exported keys | 导出密钥 |
| exporter master secret | 导出主密钥 |
| extractor | 提取器 |
| fair exchange | 公平交换 |
| fault attack | 故障攻击 |
| fault injection attack | 故障注入攻击 |
| Feistel network | 费斯妥网络 |
| Fiat–Shamir heuristic | Fiat–Shamir 启发式方法 |
| Fiat–Shamir transform | Fiat–Shamir 变换 |
| fingerprint | 指纹 |
| forger | 伪造者 |
| forgery | 伪造 |
| forward security | 前向安全 |
| fresh (instance) | 新鲜的（实例） |
| full domain hash (FDH) | 全域哈希（FDH） |
| functional encryption | 函数加密 |
| GCM (Galois/counter mode) | GCM（伽罗瓦/计数器模式） |
| general number field sieve (GNFS) | 一般数域筛法（GNFS） |
| generic group model | 泛群模型 |
| graded encoding | 分级编码 |
| group key exchange | 组密钥交换 |
| group law | 群律 |
| hardware security module (HSM) | 硬件安全模块（HSM） |
| hash chain | 哈希链 |
| hash function | 哈希函数 |
| hash proof system | 哈希证明系统 |
| hash-and-sign paradigm | 哈希-签名范式 |
| hash-based signature | 基于哈希的签名 |
| hiding | 隐藏性 |
| HKDF | HKDF |
| HMAC | HMAC |
| honest verifier zero knowledge (HVZK) | 诚实验证者零知识（HVZK） |
| HORS / HORST | HORS / HORST（短 Lamport 签名及 Merkle 树变体） |
| HOTP (HMAC-based one-time password) | HOTP（基于 HMAC 的一次性口令） |
| hybrid argument | 混合论证 |
| hybrid construction | 混合构造 |
| hybrid encryption | 混合加密 |
| IBE (identity-based encryption) | 基于身份的加密（IBE） |
| ideal cipher model | 理想密码模型 |
| ideal permutation model | 理想置换模型 |
| identification protocol | 身份识别协议 |
| identity | 身份 |
| identity misbinding attack | 身份错误绑定攻击 |
| identity protection | 身份保护 |
| implicit authentication | 隐式认证 |
| independence | 独立性 |
| indexed signature | 带索引的签名 |
| information leakage | 信息泄露 |
| information-theoretic security | 信息论安全 |
| inner product functional encryption | 内积函数加密 |
| interactive CDH (ICDH) assumption | 交互式 CDH（ICDH）假设 |
| interactive squared CDH (I2CDH) assumption | 平方交互式 CDH（I²CDH）假设 |
| iterated cipher | 迭代密码 |
| KEM (key encapsulation mechanism) | 密钥封装机制（KEM） |
| key | 密钥 |
| key compromise impersonation (KCI) attack | 密钥泄露冒充（KCI）攻击 |
| key confirmation | 密钥确认 |
| key derivation function (KDF) | 密钥派生函数（KDF） |
| key distribution center (KDC) | 密钥分发中心（KDC） |
| key escrow | 密钥托管 |
| key exchange | 密钥交换 |
| key expansion | 密钥扩展 |
| key exposure attack | 密钥暴露攻击 |
| key space | 密钥空间 |
| key stretching | 密钥拉伸 |
| key update | 密钥更新 |
| keystream | 密钥流 |
| Lamport signature | Lamport 签名 |
| language L_R | 语言 L_R |
| leftover hash lemma | 剩余哈希引理 |
| lemma | 引理 |
| linear congruential generator (LCG) | 线性同余生成器 |
| linear feedback shift register (LFSR) | 线性反馈移位寄存器 |
| little-endian | 小端序 |
| login | 登录 |
| long-term secret key | 长期私钥 |
| loosely matching | 宽松匹配 |
| low secret exponent | 低秘密指数 |
| lower bound | 下界 |
| Luby-Rackoff construction | Luby-Rackoff 构造 |
| MAC (message authentication code) | 消息认证码（MAC） |
| MAC-then-encrypt | 先 MAC 后加密（MtE） |
| malleability | 可延展性 |
| man-in-the-middle attack | 中间人攻击 |
| many-time key | 多时密钥 |
| master public key | 主公钥 |
| master secret key | 主私钥 |
| matching conversations | 匹配对话 |
| memory-hard hash function | 内存硬哈希函数 |
| Merkle puzzles | Merkle 谜题 |
| Merkle tree | Merkle 树 |
| Merkle-Damgård construction | Merkle-Damgård 构造 |
| message digest | 消息摘要 |
| message integrity | 消息完整性 |
| message space | 消息空间 |
| Miller's algorithm | Miller 算法 |
| min-entropy | 最小熵 |
| mixnet | 混网 |
| Montgomery curve | Montgomery 曲线 |
| MOV attack | MOV 攻击 |
| multi-extractability | 多重可提取性 |
| multi-key attack | 多密钥攻击 |
| multi-query | 多查询 |
| multilinear map | 多线性映射 |
| negligible | 可忽略的 |
| network communication log | 网络通信日志 |
| next-bit test | 下一位测试 |
| NMAC | NMAC |
| non-degenerate | 非退化 |
| non-interactive key exchange (NIKE) | 非交互密钥交换（NIKE） |
| non-interactive proof system | 非交互式证明系统 |
| non-interactive zero knowledge (NIZK) | 非交互式零知识（NIZK） |
| non-uniform primes | 非均匀素数 |
| nonce | 随机数（nonce） |
| notes | 注记 |
| OAEP (optimal asymmetric encryption padding) | 最优非对称加密填充（OAEP） |
| OAEP+ | OAEP+（增强版 OAEP） |
| oblivious PRF (OPRF) | 不经意伪随机函数（OPRF） |
| oblivious transfer (OT) | 不经意传输（OT） |
| offline dictionary attack | 离线字典攻击 |
| Okamoto's identification protocol | Okamoto 身份识别协议 |
| Okamoto's protocol for representations | Okamoto 表示协议 |
| one-sided authentication | 单向认证 |
| one-time key | 一次性密钥 |
| one-time MAC | 一次性 MAC |
| one-time pad (OTP) | 一次性密码本 |
| one-time password (OTP) | 一次性口令（OTP） |
| one-time signature | 一次性签名 |
| one-way function | 单向函数 |
| one-way on d iterates | d 次迭代单向（定义 14.5） |
| one-way trapdoor function | 单向陷门函数 |
| onion routing | 洋葱路由 |
| online dictionary attack | 在线字典攻击 |
| online trusted third party | 在线可信第三方 |
| online/offline signature | 在线/离线签名 |
| opening | 打开（承诺值） |
| oracle | 预言机 |
| padding | 填充 |
| padding oracle attack | 填充预言机攻击 |
| padding rule | 填充规则 |
| Paillier encryption | Paillier 加密 |
| pairing | 配对 |
| pairing-based cryptography | 基于配对的密码学 |
| parallel 1CCA security | 并行 1CCA 安全性 |
| pairwise unpredictable function (PUF) | 两两不可预测函数 |
| partner function | 合作方函数 |
| partner identity | 合作方身份 |
| partnering | 配对（partnering） |
| password | 口令 |
| password authenticated key exchange (PAKE) | 口令认证密钥交换（PAKE） |
| password file | 口令文件 |
| password manager | 密码管理器 |
| password reuse | 口令复用 |
| perfect forward secrecy (PFS) | 完美前向保密（PFS） |
| perfect security | 完美保密性 |
| permutation | 置换 |
| phishing | 钓鱼 |
| PIR (private information retrieval) | 私有信息检索（PIR） |
| PKCS1 | PKCS1（RSA 密码学标准 #1） |
| plaintext | 明文 |
| PMAC | PMAC |
| Pohlig–Hellman algorithm | Pohlig–Hellman 算法 |
| point at infinity | 无穷远点 |
| Pollard's rho algorithm | Pollard rho 算法 |
| poly-bounded | 多项式有界的 |
| post-quantum cryptography | 后量子密码学 |
| predicate encryption | 谓词加密 |
| predictor | 预测器 |
| prefix-free encoding | 无前缀编码 |
| preimage | 原像 |
| pre-image | 原像 |
| pre-shared key (PSK) | 预共享密钥（PSK） |
| pre-shared key handshake | 预共享密钥握手 |
| preprocessing attack | 预处理攻击 |
| private set intersection (PSI) | 私有集合求交（PSI） |
| probabilistic signature scheme (PSS) | 概率签名方案（PSS） |
| probability distribution | 概率分布 |
| projective hash function | 投影哈希函数 |
| proof | 证明 |
| proof by reduction | 归约证明 |
| proof idea | 证明思路 |
| proof of knowledge | 知识证明 |
| proof of possession | 持有证明 |
| proof system | 证明系统 |
| protocol | 协议 |
| prover | 证明者 |
| proxy re-encryption | 代理重加密 |
| pseudorandom function (PRF) | 伪随机函数 |
| pseudorandom generator (PRG) | 伪随机生成器 |
| pseudorandom permutation (PRP) | 伪随机置换 |
| public key | 公钥 |
| public key infrastructure (PKI) | 公钥基础设施（PKI） |
| public salt | 公开盐 |
| public-key encryption | 公钥加密 |
| q-time signature | q 次签名 |
| quantum attack | 量子攻击 |
| quantum computer | 量子计算机 |
| qubit | 量子比特 |
| rainbow table | 彩虹表 |
| random function | 真随机函数 |
| random oracle model | 随机预言机模型 |
| random permutation | 随机置换 |
| random self-reducibility | 随机自归约性 |
| random variable | 随机变量 |
| randomized counter mode | 随机化计数器模式 |
| randomized encryption | 随机化加密 |
| randomness extractor | 随机性提取器 |
| range proof | 范围证明 |
| rate | 速率 |
| reduction | 归约 |
| relation R | 关系 R |
| replay attack | 重放攻击 |
| representation problem | 表示问题 |
| revocable broadcast encryption | 可撤销广播加密 |
| rewinding | 回绕 |
| rogue-key attack | 恶意密钥攻击 |
| role | 角色 |
| round cipher | 轮密码 |
| round function | 轮函数 |
| round key | 轮密钥 |
| RSA assumption | RSA 假设 |
| RSA challenge numbers | RSA 挑战数 |
| RSA modulus | RSA 模数 |
| S/KEY | S/KEY |
| SAEP | SAEP（简化 OAEP 填充） |
| safe (instance) | 安全的（实例） |
| salt | 盐 |
| Schnorr identification protocol | Schnorr 身份识别协议 |
| Schnorr signature scheme | Schnorr 签名方案 |
| second factor | 第二因素 |
| second preimage | 第二原像 |
| secret key (sk) | 私钥 |
| secret salt | 秘密盐 |
| security question | 安全问题 |
| security twist | 安全转折 |
| seed | 种子 |
| selective security | 选择性安全 |
| semantic security | 语义安全 |
| server | 服务器 |
| server compromise | 服务器被攻陷 |
| server name indication (SNI) | 服务器名称指示（SNI） |
| session key | 会话密钥 |
| session key establishment algorithm | 会话密钥建立算法 |
| session resumption | 会话恢复 |
| SHA-1 | SHA-1 |
| SHA-256 | SHA-256 |
| SHA-3 | SHA-3 |
| SHAKE | SHAKE |
| Shannon cipher | 香农密码 |
| Shor's algorithm | Shor 算法 |
| side-channel attack | 侧信道攻击 |
| Sigma protocol | Sigma 协议 |
| signature aggregation | 签名聚合 |
| signature scheme | 签名方案 |
| signcryption | 签名加密（signcryption） |
| signing key | 签名密钥 |
| simulation sound ZK | 模拟可靠零知识 |
| simulation soundness | 模拟可靠性 |
| simulator | 模拟器 |
| slow hash function | 慢哈希函数 |
| smooth projective hash function | 平滑投影哈希函数 |
| SNARK (succinct non-interactive zero-knowledge proof) | SNARK（简洁非交互式零知识证明） |
| special computational HVZK (special cHVZK) | 特殊计算 HVZK（特殊 cHVZK） |
| special honest verifier zero knowledge (special HVZK) | 特殊诚实验证者零知识（特殊 HVZK） |
| special soundness | 特殊可靠性 |
| sponge construction | 海绵构造 |
| square root time algorithm | 平方根时间算法 |
| squeeze | 挤出 |
| SSH | SSH |
| state | 状态 |
| stateless signature | 无状态签名 |
| static Diffie–Hellman (SDH) | 静态 Diffie–Hellman（SDH） |
| statically secure | 静态安全的 |
| station to station (STS) protocol | 站对站（STS）协议 |
| statistical indistinguishability | 统计不可区分性 |
| stream cipher | 流密码 |
| strong password | 强口令 |
| strongly binding aggregate signature | 强绑定聚合签名 |
| strongly unpredictable ciphertext | 强不可预测的密文 |
| subset sum generator | 子集和生成器 |
| substitution cipher | 替换密码 |
| super-poly | 超多项式的 |
| tag | 标签 |
| target collision resistance (TCR) | 目标抗碰撞性 |
| TESLA | TESLA（广播认证协议） |
| theorem | 定理 |
| ticket | 票据 |
| timing attack | 计时攻击 |
| TLS | TLS |
| torsion group | 挠群 |
| TOTP (time-based one-time password) | TOTP（基于时间的一次性口令） |
| transcript | 抄本 |
| trapdoor function | 陷门函数 |
| trapdoor permutation | 陷门置换 |
| tree construction | 树构造 |
| treehash | treehash 算法（Merkle 树遍历） |
| trusted third party (TTP) | 可信第三方（TTP） |
| tweakable block cipher | 可调分组密码 |
| two-key nest | 双密钥嵌套 |
| two-time pad | 两次一密 |
| unconditional security | 无条件安全 |
| uniform distribution | 均匀分布 |
| union bound | 联合界 |
| universal hash function (UHF) | 通用哈希函数（UHF） |
| universal2 hash function | 二次通用哈希函数 |
| user registration algorithm | 用户注册算法 |
| variable length one-time pad | 变长一次性密码本 |
| verifiable random function (VRF) | 可验证随机函数（VRF） |
| verification | 验证 |
| verification key | 验证密钥 |
| verifier | 验证者 |
| vulnerable (instance) | 脆弱的（实例） |
| Waters hash | Waters 哈希 |
| weak password | 弱口令 |
| Weierstrass form | Weierstrass 形式 |
| WEP (Wired Equivalent Privacy) | 有线等效保密（WEP） |
| Winternitz one-time signature | Winternitz 一次性签名 |
| witness | 证据 |
| witness independence | 证据无关性 |
| witness independent protocol | 证据无关协议 |
| WPA3 | WPA3（Wi‑Fi 保护接入 3） |
| XEX | XEX |
| XTS | XTS |
| zero knowledge | 零知识 |
