(ns aoc.y2021.d21
  (:require [clojure.string :as str]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (map (partial re-find #"\d$"))
       (map #(Long/parseLong %))
       (map dec)
       vec))

(defn move [pos dist]
  (mod (+ pos dist) 10))

(defn simple-play [{:keys [player rolls] :as game}]
  (let [dist (reduce + (take 3 rolls))
        pos (move (get-in game [:pos player]) dist)]
    (-> game
        (assoc-in [:pos player] pos)
        (update-in [:scores player] + (inc pos))
        (update :player #(mod (inc %) 2))
        (update :roll-count + 3)
        (update :rolls #(drop 3 %)))))

(defn part-1 [input]
  (let [pos (parse-input input)
        game {:pos pos
              :scores [0 0]
              :player 0
              :roll-count 0
              :rolls (cycle (range 1 101))}
        {:keys [scores roll-count]} (->> game
                                         (iterate simple-play)
                                         (map #(dissoc % :rolls))
                                         (drop-while (fn [{[p1 p2] :scores}]
                                                       (and (< p1 1000) (< p2 1000))))
                                         first)
        loser (apply min scores)]
    (* loser roll-count)))

(def dirac-rolls (frequencies [3 4 5 4 5 6 5 6 7 4 5 6 5 6 7 6 7 8 5 6 7 6 7 8 7 8 9]))

(defn play [{:keys [positions->games player winners]}]
  (reduce-kv (fn [m positions games]
               (reduce-kv (fn [m scores num]
                            (reduce-kv (fn [m roll freq]
                                         (let [pos (mod (+ (get positions player) roll) 10)
                                               new-tracks (assoc positions player pos)
                                               new-scores (update scores player + (inc pos))]
                                           (if (< (nth new-scores player) 21)
                                             (update-in m [:positions->games new-tracks new-scores] (fnil + 0) (* num freq))
                                             (update-in m [:winners player] (fnil + 0) (* num freq)))))
                                       m
                                       dirac-rolls))
                          m
                          games))
             {:player (mod (inc player) 2) :winners winners}
             positions->games))

(defn part-2 [input]
  (let [starting-pos (parse-input input)]
    (->> {:player 0 :positions->games {starting-pos {[0 0] 1}}}
         (iterate play)
         (drop-while :positions->games)
         first
         :winners
         vals
         sort
         last)))
