FROM fedora:41
ARG NETBEANS_VERSION=32
ENV USERNAME=developer

RUN dnf install -y \
      curl unzip git xterm fontconfig \
      dejavu-sans-fonts dejavu-sans-mono-fonts \
      java-21-openjdk-devel \
      libX11 libXext libXrender libXtst libXi libXrandr freetype \
      xorg-x11-server-Xvfb xdpyinfo openbox x11vnc \
      novnc python3-websockify \
    && dnf clean all

RUN (curl -fsSL "https://downloads.apache.org/netbeans/netbeans/${NETBEANS_VERSION}/netbeans-${NETBEANS_VERSION}-bin.zip" -o /tmp/nb.zip \
      || curl -fsSL "https://archive.apache.org/dist/netbeans/netbeans/${NETBEANS_VERSION}/netbeans-${NETBEANS_VERSION}-bin.zip" -o /tmp/nb.zip) \
    && unzip -q /tmp/nb.zip -d /opt \
    && rm /tmp/nb.zip \
    && chmod +x /opt/netbeans/bin/netbeans \
    && ln -s /opt/netbeans/bin/netbeans /usr/local/bin/netbeans

COPY --chmod=755 <<'EOF' /usr/local/bin/start.sh
#!/bin/sh
export DISPLAY=:1
Xvfb :1 -screen 0 ${RESOLUTION:-1600x900x24} -nolisten tcp &
until xdpyinfo >/dev/null 2>&1; do sleep 0.2; done
openbox &
x11vnc -display :1 -forever -shared -nopw -localhost -rfbport 5900 -quiet &
websockify --web /usr/share/novnc 6080 localhost:5900 &
exec netbeans --jdkhome /usr/lib/jvm/java-21-openjdk
EOF

RUN useradd -m ${USERNAME} \
    && mkdir -p /tmp/.X11-unix && chmod 1777 /tmp/.X11-unix \
    && mkdir -p /home/${USERNAME}/NetBeansProjects /home/${USERNAME}/.netbeans \
    && chown -R ${USERNAME}:${USERNAME} /home/${USERNAME} \
    && fc-cache -f

ENV HOME=/home/${USERNAME}
ENV NO_AT_BRIDGE=1
USER ${USERNAME}

EXPOSE 6080
CMD ["/usr/local/bin/start.sh"]