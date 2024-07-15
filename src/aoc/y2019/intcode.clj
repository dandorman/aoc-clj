(ns aoc.y2019.intcode)

(defn add [{:keys [program ip] :as state}]
  (let [a (nth program (+ ip 1))
        b (nth program (+ ip 2))
        c (nth program (+ ip 3))]
    (-> state
        (update :program assoc c (+ (nth program a)
                                    (nth program b)))
        (update :ip + 4))))

(defn mult [{:keys [program ip] :as state}]
  (let [a (nth program (+ ip 1))
        b (nth program (+ ip 2))
        c (nth program (+ ip 3))]
    (-> state
        (update :program assoc c (* (nth program a)
                                    (nth program b)))
        (update :ip + 4))))

(defn execute [program]
  (loop [{:keys [program ip]} {:program program :ip 0}]
    (let [opcode (nth program ip)]
      (case opcode
        99 program
        1 (recur (add {:program program :ip ip}))
        2 (recur (mult {:program program :ip ip}))
        (throw (ex-info "invalid opcode" {:opcode opcode}))))))
