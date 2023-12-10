(ns aoc.y2023.d07
  (:require
    [clojure.string :as str]))

(defn parse-line [line]
  (let [[cards bid] (str/split line #"\s+")
        cards (vec cards)
        bid (Long/parseLong bid)]
    [cards bid]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (mapv parse-line)))

(defn strength [cards]
  (let [freqs (frequencies cards)
        counts (into #{} (vals freqs))]
    (cond
      ; five of a kind
      (counts 5)
      7

      ; four of a kind
      (counts 4)
      6

      ; full house
      (and (counts 3) (counts 2))
      5

      ; three of a kind
      (counts 3)
      4

      ; two pairs
      (= 2 (-> freqs vals frequencies (get 2)))
      3

      ; one pair
      (counts 2)
      2

      :else ; high card
      1)))

(def card->value {\2 2
                  \3 3
                  \4 4
                  \5 5
                  \6 6
                  \7 7
                  \8 8
                  \9 9
                  \T 10
                  \J 11
                  \Q 12
                  \K 13
                  \A 14})

(def card->value-2 (-> card->value (dissoc \J) (assoc \J 0)))

(defn compare-cards [card->value cards-a cards-b]
  (reduce (fn [_ idx]
            (let [card-a (card->value (nth cards-a idx))
                  card-b (card->value (nth cards-b idx))]
              (cond
                (< card-a card-b) (reduced -1)
                (< card-b card-a) (reduced 1)
                :else 0)))
          0
          (range 5)))

(defn compare-hands [[cards-a _] [cards-b _]]
  (let [strength-a (strength cards-a)
        strength-b (strength cards-b)]
    (cond
      (< strength-a strength-b)
      -1

      (< strength-b strength-a)
      1

      :else
      (compare-cards card->value cards-a cards-b))))

(defn score-hand [idx [_ bid]]
  (* (inc idx) bid))

(defn part-1 [input]
  (let [hands (parse-input input)
        hands (into [] (sort compare-hands hands))]
    (transduce (map-indexed score-hand) + 0 hands)))

(defn strength-2 [joker? cards]
  (let [freqs (frequencies cards)
        jokers (freqs \J 0)
        freqs (dissoc freqs \J)
        [high-card] (reduce-kv (fn [[hi most :as acc] card freq]
                                 (cond
                                   (< most freq)
                                   [card freq]

                                   (and (= most freq) (< (card->value-2 hi) (card->value-2 card)))
                                   [card freq]

                                   :else
                                   [hi most]))
                               [nil 0]
                               freqs)
        high-card (or high-card \A)
        freqs (update freqs high-card (fnil + 0) jokers)
        counts (into #{} (vals freqs))]
    (cond
      ; five of a kind
      (counts 5)
      7

      ; four of a kind
      (counts 4)
      6

      ; full house
      (and (counts 3) (counts 2))
      5

      ; three of a kind
      (counts 3)
      4

      ; two pairs
      (= 2 (-> freqs vals frequencies (get 2)))
      3

      ; one pair
      (counts 2)
      2

      :else ; high card
      1)))

(defn compare-hands-2 [joker? [cards-a _] [cards-b _]]
  (let [strength-a (strength-2 joker? cards-a)
        strength-b (strength-2 joker? cards-b)]
    (cond
      (< strength-a strength-b)
      -1

      (< strength-b strength-a)
      1

      :else
      (compare-cards (if joker? card->value-2 card->value)
                     cards-a cards-b))))

(defn part-2 [input]
  (let [hands (parse-input input)
        hands (into [] (sort (partial compare-hands-2 true) hands))]
    (transduce (map-indexed score-hand) + 0 hands)))

(comment
  (require 'hashp.core)
  (require '[aoc.util :as u])
  (let [in (u/input 2023 7 #_"example")]
    (part-2 in)))
