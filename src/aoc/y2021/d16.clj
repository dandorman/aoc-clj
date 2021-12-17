(ns aoc.y2021.d16
  (:require [clojure.walk :as walk]))

(def hex->bin
  {\0 "0000"
   \1 "0001"
   \2 "0010"
   \3 "0011"
   \4 "0100"
   \5 "0101"
   \6 "0110"
   \7 "0111"
   \8 "1000"
   \9 "1001"
   \A "1010"
   \B "1011"
   \C "1100"
   \D "1101"
   \E "1110"
   \F "1111"})

(defn parse-input [input]
  (apply str (mapcat hex->bin input)))

(defn parse-bin [s]
  (Integer/parseInt s 2))

(declare parse-packet)

(defmulti parse-sub-packet (fn [type _] type))

(defmethod parse-sub-packet \0
  [_ packet]
  (let [packets-length (parse-bin (subs packet 0 15))
        sub-packets (loop [packet' (subs packet 15 (+ 15 packets-length))
                           sub-packets []]
                      (if (empty? packet')
                        sub-packets
                        (let [[sub-packet packet'] (parse-packet packet')]
                          (recur packet' (conj sub-packets sub-packet)))))]
    [sub-packets (subs packet (+ 15 packets-length))]))

(defmethod parse-sub-packet \1
  [_ packet]
  (let [num-packets (parse-bin (subs packet 0 11))
        [sub-packets packet] (->> [[] (subs packet 11)]
                                  (iterate (fn [[sub-packets packet]]
                                             (let [[sub-packet packet] (parse-packet packet)]
                                               [(conj sub-packets sub-packet) packet])))
                                 (drop num-packets)
                                 first)]
    [sub-packets packet]))

(defmulti parse-type (fn [_ type _] type))

(defmethod parse-type 0
  [version type packet]
  (let [length-type (first packet)
        [sub-packets packet] (parse-sub-packet length-type (subs packet 1))]
    [{:version version
      :type type
      :sub-packets sub-packets
      :val (transduce (map :val) + sub-packets)}
     packet]))

(defmethod parse-type 1
  [version type packet]
  (let [length-type (first packet)
        [sub-packets packet] (parse-sub-packet length-type (subs packet 1))]
    [{:version version
      :type type
      :sub-packets sub-packets
      :val (transduce (map :val) * sub-packets)}
     packet]))

(defmethod parse-type 2
  [version type packet]
  (let [length-type (first packet)
        [sub-packets packet] (parse-sub-packet length-type (subs packet 1))]
    [{:version version
      :type type
      :sub-packets sub-packets
      :val (apply min (map :val sub-packets))}
     packet]))

(defmethod parse-type 3
  [version type packet]
  (let [length-type (first packet)
        [sub-packets packet] (parse-sub-packet length-type (subs packet 1))]
    [{:version version
      :type type
      :sub-packets sub-packets
      :val (apply max (map :val sub-packets))}
     packet]))

(defmethod parse-type 4
  [version type packet]
  (let [sb (StringBuilder.)
        packet (loop [packet packet]
                 (let [chunk (subs packet 0 5)
                       flag (first chunk)
                       chunk (subs chunk 1)
                       packet (subs packet 5)]
                   (.append sb chunk) ; note this gross little side effect
                   (if (= \0 flag)
                     packet
                     (recur packet))))
        val (Long/parseLong (str sb) 2)]
    [{:version version
      :type type
      :val val}
     packet]))

(defmethod parse-type 5
  [version type packet]
  (let [length-type (first packet)
        [sub-packets packet] (parse-sub-packet length-type (subs packet 1))]
    [{:version version
      :type type
      :sub-packets sub-packets
      :val (if (apply > (map :val sub-packets)) 1 0)}
     packet]))

(defmethod parse-type 6
  [version type packet]
  (let [length-type (first packet)
        [sub-packets packet] (parse-sub-packet length-type (subs packet 1))]
    [{:version version
      :type type
      :sub-packets sub-packets
      :val (if (apply < (map :val sub-packets)) 1 0)}
     packet]))

(defmethod parse-type 7
  [version type packet]
  (let [length-type (first packet)
        [sub-packets packet] (parse-sub-packet length-type (subs packet 1))]
    [{:version version
      :type type
      :sub-packets sub-packets
      :val (if (apply = (map :val sub-packets)) 1 0)}
     packet]))

(defmethod parse-type :default
  [version type packet]
  (throw (ex-info "invalid type" {:version version :type type :packet packet})))

(defn parse-packet [packet]
  (let [version (parse-bin (subs packet 0 3))
        type (parse-bin (subs packet 3 6))
        [parsed packet] (parse-type version type (subs packet 6))]
    [parsed packet]))

(defn part-1 [input]
  (let [bin (parse-input input)
        parsed (parse-packet bin)
        version-sum (atom 0)]
    (walk/postwalk
      #(if (map? %)
         (do
           (swap! version-sum + (:version %))
           %)
         %)
      parsed)
    @version-sum))

(defn part-2 [input]
  (let [bin (parse-input input)
        [{val :val}] (parse-packet bin)]
    val))
