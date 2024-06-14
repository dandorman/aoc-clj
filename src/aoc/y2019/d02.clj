(ns aoc.y2019.d02
  (:require
    [clojure.edn :as edn]))

(defn parse-input [input]
  (edn/read-string (str \[ input \])))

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

(defn intcode [program]
  (loop [{:keys [program ip] :as state} {:program program :ip 0}]
    (let [opcode (nth program ip)]
      (case opcode
        99 program
        1 (recur (add {:program program :ip ip}))
        2 (recur (mult {:program program :ip ip}))
        (throw (ex-info "invalid opcode" {:opcode opcode}))))))

(defn part-1 [input]
  (let [program (parse-input input)
        program (-> program (assoc 1 12) (assoc 2 2))]
    (first (intcode program))))

(defn part-2 [input]
  (let [program (parse-input input)]
    (first
      (for [noun (range 100)
            verb (range 100)
            :let [program (-> program (assoc 1 noun) (assoc 2 verb))
                  result (first (intcode program))]
            :when (= result 19690720)]
        (+ (* 100 noun) verb)))))
