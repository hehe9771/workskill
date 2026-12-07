#!/usr/bin/env python3
"""attack/lib/tlsprofiles.py — TLS 指纹档位（浏览器近似）。

能控制的（stdlib ssl 的边界内）：
  * TLS 版本区间（min/max）
  * 加密套件顺序（set_ciphers）
  * ALPN 列表（h2 / http/1.1）
  * ECDH 曲线（set_ecdh_curve，尽力而为）

控制不了的（必须换 TLS 栈才有）：
  * TLS 扩展的顺序与集合 —— 这正是 JA3 哈希的主体，所以**是近似不是伪装成浏览器**。
    真实 JA3 一致需要 uTLS / 浏览器栈（curl-impersonate、Playwright）。

用途：让 ClientHello 至少比 CPython 默认更像浏览器（套件顺序 + ALPN + 版本），
降低「一眼脚本」的概率；不要把它当成 WAF 绕过的银弹。
"""

PROFILES = {
    # CPython 默认：什么都不改
    "python": {
        "min_version": None,
        "max_version": None,
        "ciphers": None,
        "alpn": ["http/1.1"],
        "curve": None,
        "_note": "CPython/OpenSSL 默认特征",
    },
    # Chrome 120+ 的常见组合（套件顺序按浏览器的偏好排）
    "chrome": {
        "min_version": "TLSv1.2",
        "max_version": "TLSv1.3",
        "ciphers": (
            "ECDHE-ECDSA-AES128-GCM-SHA256:ECDHE-RSA-AES128-GCM-SHA256:"
            "ECDHE-ECDSA-AES256-GCM-SHA384:ECDHE-RSA-AES256-GCM-SHA384:"
            "ECDHE-ECDSA-CHACHA20-POLY1305:ECDHE-RSA-CHACHA20-POLY1305:"
            "ECDHE-RSA-AES128-SHA:ECDHE-RSA-AES256-SHA:"
            "AES128-GCM-SHA256:AES256-GCM-SHA384"
        ),
        "alpn": ["h2", "http/1.1"],
        "curve": "X25519",
        "_note": "Chrome 风格：TLS1.2+、GCM/CHACHA 优先、ALPN h2",
    },
    "firefox": {
        "min_version": "TLSv1.2",
        "max_version": "TLSv1.3",
        "ciphers": (
            "ECDHE-ECDSA-AES128-GCM-SHA256:ECDHE-RSA-AES128-GCM-SHA256:"
            "ECDHE-ECDSA-CHACHA20-POLY1305:ECDHE-RSA-CHACHA20-POLY1305:"
            "ECDHE-ECDSA-AES256-GCM-SHA384:ECDHE-RSA-AES256-GCM-SHA384:"
            "ECDHE-RSA-AES128-SHA:ECDHE-RSA-AES256-SHA"
        ),
        "alpn": ["h2", "http/1.1"],
        "curve": "prime256v1",
        "_note": "Firefox 风格：CHACHA 提前、P-256 优先",
    },
    "safari": {
        "min_version": "TLSv1.2",
        "max_version": "TLSv1.3",
        "ciphers": (
            "ECDHE-ECDSA-AES256-GCM-SHA384:ECDHE-ECDSA-AES128-GCM-SHA256:"
            "ECDHE-RSA-AES256-GCM-SHA384:ECDHE-RSA-AES128-GCM-SHA256:"
            "ECDHE-ECDSA-CHACHA20-POLY1305:ECDHE-RSA-CHACHA20-POLY1305"
        ),
        "alpn": ["h2", "http/1.1"],
        "curve": "prime256v1",
        "_note": "Safari 风格：AES-256 优先",
    },
}

DEFAULT_PROFILE = "python"


def get(name):
    if not name:
        return PROFILES[DEFAULT_PROFILE]
    if name not in PROFILES:
        raise KeyError("未知 TLS 指纹档位: %s（可选: %s）"
                       % (name, ", ".join(sorted(PROFILES))))
    return PROFILES[name]


def apply(ctx_ssl, name=None):
    """把档位套到 SSLContext 上；返回实际生效的描述（不支持的项记为 skipped）。"""
    prof = get(name)
    applied = {"profile": name or DEFAULT_PROFILE, "skipped": []}

    if prof["min_version"]:
        try:
            import ssl
            ctx_ssl.minimum_version = getattr(ssl.TLSVersion, prof["min_version"].replace("TLSv", "TLSv")
                                              .replace(".", "_"), ssl.TLSVersion.TLSv1_2)
        except Exception:  # noqa: BLE001 - 老 OpenSSL 可能不支持
            applied["skipped"].append("min_version")
    if prof["max_version"]:
        try:
            import ssl
            ctx_ssl.maximum_version = getattr(ssl.TLSVersion,
                                              prof["max_version"].replace(".", "_"),
                                              ssl.TLSVersion.TLSv1_3)
        except Exception:  # noqa: BLE001
            applied["skipped"].append("max_version")
    if prof["ciphers"]:
        try:
            ctx_ssl.set_ciphers(prof["ciphers"])
        except Exception:  # noqa: BLE001 - 某些套件在特定 OpenSSL 上不存在
            applied["skipped"].append("ciphers")
    if prof["alpn"]:
        try:
            ctx_ssl.set_alpn_protocols(prof["alpn"])
        except NotImplementedError:
            applied["skipped"].append("alpn")
    if prof["curve"]:
        try:
            ctx_ssl.set_ecdh_curve(prof["curve"])
        except Exception:  # noqa: BLE001
            applied["skipped"].append("curve")
    return applied


def describe(name=None):
    prof = get(name)
    return {
        "profile": name or DEFAULT_PROFILE,
        "min_version": prof["min_version"],
        "max_version": prof["max_version"],
        "alpn": list(prof["alpn"] or []),
        "curve": prof["curve"],
        "cipher_count": len(prof["ciphers"].split(":")) if prof["ciphers"] else 0,
        "note": prof["_note"],
    }


def names():
    return sorted(PROFILES)