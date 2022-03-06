(ns aoc.y2020.d22
  (:require [clojure.string :as str]))

(defn parse-deck [input]
  (->> input
       str/split-lines
       (drop 1)
       (map #(Long/parseLong %))
       (into [])))

(defn parse-input [input]
  (let [decks (str/split input #"\n\n")
        [player1 player2] (map parse-deck decks)]
    [player1 player2]))

(defn play [player1 player2]
  (cond
    (empty? player1) player2
    (empty? player2) player1
    :else (let [[p1 & p1cards] player1
                [p2 & p2cards] player2]
            (if (< p1 p2)
              (recur p1cards (concat p2cards [p2 p1]))
              (recur (concat p1cards [p1 p2]) p2cards)))))

(defn part-1 [input]
  (let [[player1 player2] (parse-input input)
        winner (play player1 player2)]
    (->> (map #(* %1 %2) (reverse winner) (iterate inc 1))
         (reduce +))))

(defn recursive-play [[[player1 player2 :as round] & games] [game-history & history]]
  (cond
    (or (contains? game-history round)
        (empty? player2))
    (if (empty? games)
      player1
      (let [[round' & games'] games
            [[p1 & player1'] [p2 & player2']] round'
            [game-history' & history'] history]
        (recur
          (conj games' [(concat player1' [p1 p2]) player2'])
          (conj history' (conj game-history' round')))))

    (empty? player1)
    (if (empty? games)
      player2
      (let [[round' & games'] games
            [[p1 & player1'] [p2 & player2']] round'
            [game-history' & history'] history]
        (recur
          (conj games' [player1' (concat player2' [p2 p1])])
          (conj history' (conj game-history' round')))))

    :else (let [[p1 & player1'] player1
                [p2 & player2'] player2]
            (if (or (< (count player1') p1)
                    (< (count player2') p2))
              (if (< p1 p2)
                (recur
                  (conj games [player1' (concat player2' [p2 p1])])
                  (conj history (conj game-history round)))
                (recur
                  (conj games [(concat player1' [p1 p2]) player2'])
                  (conj history (conj game-history round))))
              (recur
                (conj games round [(take p1 player1') (take p2 player2')])
                (conj history game-history #{}))))))

(defn part-2 [input]
  (let [[player1 player2] (parse-input input)
        winner (recursive-play (list [player1 player2]) (list #{}))]
    (->> (map #(* %1 %2) (reverse winner) (iterate inc 1))
         (reduce +))))
