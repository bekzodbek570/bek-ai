module.exports = async function handler(req, res) {
  res.setHeader("Access-Control-Allow-Origin", "*");
  res.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
  res.setHeader("Access-Control-Allow-Headers", "Content-Type");

  if (req.method === "OPTIONS") {
    return res.status(204).end();
  }

  if (req.method !== "POST") {
    return res.status(405).json({ error: "POST only" });
  }

  const apiKey = process.env.OPENAI_API_KEY;

  if (!apiKey) {
    return res.status(500).json({
      error: "OPENAI_API_KEY sozlanmagan"
    });
  }

  try {
    const body = typeof req.body === "string"
      ? JSON.parse(req.body)
      : req.body;

    const message = body?.message?.trim();

    if (!message) {
      return res.status(400).json({
        error: "Xabar bo‘sh"
      });
    }

    if (message.length > 4000) {
      return res.status(413).json({
        error: "Xabar juda uzun"
      });
    }

    const response = await fetch(
      "https://api.openai.com/v1/responses",
      {
        method: "POST",
        headers: {
          "Authorization": "Bearer " + apiKey,
          "Content-Type": "application/json"
        },
        body: JSON.stringify({
          model: "gpt-4.1-mini",
          instructions: "Sen BEK AI nomli aqlli yordamchisan. Faqat o‘zbek tilida gapir. Javoblaring tushunarli va qisqa bo‘lsin. Telefon amallarini bajargandek yolg‘on gapirma.",
          input: message,
          max_output_tokens: 500
        })
      }
    );

    const data = await response.json();

    if (!response.ok) {
      console.error(data);
      return res.status(502).json({
        error: "OpenAI xizmatida xatolik"
      });
    }

    const reply = (data.output || [])
      .filter(item => item.type === "message")
      .flatMap(item => item.content || [])
      .filter(item => item.type === "output_text")
      .map(item => item.text)
      .join("\n");

    return res.status(200).json({
      reply: reply || "Hozir javob bera olmadim."
    });

  } catch (error) {
    console.error(error);

    return res.status(500).json({
      error: "Server xatosi"
    });
  }
};
