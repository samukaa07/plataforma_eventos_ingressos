import { useEffect, useRef, useState } from 'react';
import { Html5Qrcode } from 'html5-qrcode';
import { PortariaApi } from '../api/endpoints';
import type { RespostaDeValidacao } from '../types';
import { extractErrorMessage } from '../api/client';

const QR_ELEMENT_ID = 'gate-qr-reader';

const estiloPorResultado: Record<string, { classe: string; emoji: string; titulo: string }> = {
  VALIDO: { classe: 'gate-result--ok', emoji: '✅', titulo: 'Ingresso válido' },
  INVALIDO: { classe: 'gate-result--fail', emoji: '⛔', titulo: 'Ingresso inválido' },
  JA_UTILIZADO: { classe: 'gate-result--warn', emoji: '⚠️', titulo: 'Ingresso já utilizado' },
  EVENTO_ERRADO: { classe: 'gate-result--warn', emoji: '🚫', titulo: 'Evento errado' },
};

export default function GatePage() {
  const [codigo, setCodigo] = useState('');
  const [resultado, setResultado] = useState<RespostaDeValidacao | null>(null);
  const [erro, setErro] = useState<string | null>(null);
  const [validando, setValidando] = useState(false);
  const [cameraAtiva, setCameraAtiva] = useState(false);
  const scannerRef = useRef<Html5Qrcode | null>(null);
  const validandoRef = useRef(false);

  const extrairCodigo = (texto: string): string => {
    // O QR do ingresso codifica a URL de compartilhamento (/share/<codigo>).
    // Se o texto lido parecer uma URL, extraímos apenas o segmento final (o código).
    try {
      const url = new URL(texto.trim());
      const partes = url.pathname.split('/').filter(Boolean);
      // /share/<codigo> → último segmento é o código
      if (partes.length >= 2 && partes[partes.length - 2] === 'share') {
        return partes[partes.length - 1];
      }
    } catch {
      // não é URL — assume que é o código digitado diretamente
    }
    return texto.trim();
  };

  const validar = async (codigoLido: string) => {
    if (validandoRef.current) return;
    validandoRef.current = true;
    setValidando(true);
    setErro(null);
    try {
      const resposta = await PortariaApi.validar(extrairCodigo(codigoLido));
      setResultado(resposta);
    } catch (err) {
      setErro(extractErrorMessage(err));
      setResultado(null);
    } finally {
      setValidando(false);
      setTimeout(() => {
        validandoRef.current = false;
      }, 1500);
    }
  };

  const aoSubmeterManual = (e: React.FormEvent) => {
    e.preventDefault();
    if (!codigo.trim()) return;
    validar(codigo);
  };

  const ligarCamera = async () => {
    setErro(null);
    try {
      const scanner = new Html5Qrcode(QR_ELEMENT_ID);
      scannerRef.current = scanner;
      await scanner.start(
        { facingMode: 'environment' },
        { fps: 10, qrbox: { width: 250, height: 250 } },
        (textoLido) => {
          validar(textoLido);
        },
        () => {
          // erro de leitura de frame - ignorado, é esperado enquanto não há QR no quadro
        },
      );
      setCameraAtiva(true);
    } catch (err) {
      setErro('Não foi possível acessar a câmera. Use a digitação manual do código.');
      console.error(err);
    }
  };

  const desligarCamera = async () => {
    const scanner = scannerRef.current;
    if (scanner) {
      try {
        await scanner.stop();
        await scanner.clear();
      } catch {
        // ignora erro ao parar caso já esteja parado
      }
    }
    setCameraAtiva(false);
  };

  useEffect(() => () => {
    scannerRef.current?.stop().catch(() => undefined);
  }, []);

  const infoResultado = resultado ? estiloPorResultado[resultado.resultado] : null;

  return (
    <div className="page gate-page">
      <h1>Portaria — validação de ingressos</h1>
      <p className="muted">Aponte a câmera para o QR do ingresso ou digite o código manualmente.</p>

      <div className="gate-grid">
        <div className="gate-camera-card">
          <div id={QR_ELEMENT_ID} className="gate-camera" />
          {!cameraAtiva ? (
            <button className="btn btn--primary btn--block" onClick={ligarCamera}>
              📷 Ligar câmera
            </button>
          ) : (
            <button className="btn btn--ghost btn--block" onClick={desligarCamera}>
              Desligar câmera
            </button>
          )}
        </div>

        <div className="gate-manual-card">
          <h2>Digitação manual</h2>
          <form onSubmit={aoSubmeterManual}>
            <input
              value={codigo}
              onChange={(e) => setCodigo(e.target.value)}
              placeholder="Cole ou digite o código do ingresso"
            />
            <button className="btn btn--primary btn--block" type="submit" disabled={validando}>
              {validando ? 'Validando…' : 'Validar código'}
            </button>
          </form>

          {erro && <div className="alert alert--error">{erro}</div>}

          {infoResultado && resultado && (
            <div className={`gate-result ${infoResultado.classe}`}>
              <span className="gate-result__emoji">{infoResultado.emoji}</span>
              <div>
                <strong>{infoResultado.titulo}</strong>
                <p>{resultado.mensagem}</p>
                {resultado.tituloEvento && <p className="muted small">Evento: {resultado.tituloEvento}</p>}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
